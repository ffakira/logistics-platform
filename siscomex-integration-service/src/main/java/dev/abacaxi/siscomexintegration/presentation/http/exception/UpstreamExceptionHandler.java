package dev.abacaxi.siscomexintegration.presentation.http.exception;

import dev.abacaxi.siscomexintegration.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.domain.exception.InvalidDeclarationTransitionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.SocketTimeoutException;
import java.util.concurrent.TimeoutException;

/**
 * Centralizes exception handling for the Siscomex integration HTTP layer.
 *
 * <p>Translates application exceptions and failures originating from upstream
 * Siscomex services into standardized HTTP responses using
 * {@link ProblemDetail}. Internal exception details and upstream response
 * bodies are intentionally excluded from client-facing responses.</p>
 *
 * <p>Upstream HTTP statuses are mapped to appropriate gateway responses,
 * while connection failures are distinguished from timeout failures.</p>
 */
@RestControllerAdvice
public class UpstreamExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(UpstreamExceptionHandler.class);

    /**
     * Handles requests for customs declarations that do not exist.
     *
     * @param exception the exception indicating that the declaration was not found
     * @return a 404 Problem Detail describing the missing declaration
     */
    @ExceptionHandler(CustomsDeclarationNotFoundException.class)
    public ProblemDetail handleNotFound(
            CustomsDeclarationNotFoundException exception
    ) {
        return problem(
                HttpStatus.NOT_FOUND,
                "Declaration not found",
                "The requested customs declaration could not be found."
        );
    }

    /**
     * Handles attempts to perform invalid customs declaration state transitions.
     *
     * @param exception the exception describing the invalid state transition
     * @return a 409 Problem Detail describing the state conflict
     */
    @ExceptionHandler(InvalidDeclarationTransitionException.class)
    public ProblemDetail handleInvalidDeclarationTransition(
            InvalidDeclarationTransitionException exception
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "Invalid declaration transition",
                "The customs declaration cannot transition from its current status."
        );
    }

    /**
     * Handles Spring MVC exceptions carrying an explicit HTTP status.
     *
     * @param exception the exception containing the intended HTTP status
     * @return a response preserving the original HTTP status
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleResponseStatus(
            ResponseStatusException exception
    ) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                exception.getStatusCode(),
                "The request could not be completed."
        );
        detail.setTitle("Request failed");

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(detail);
    }

    /**
     * Handles requests rejected by method-level Spring Security authorization.
     *
     * @param exception the authorization exception
     * @return a 403 Problem Detail
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(
            AccessDeniedException exception
    ) {
        return problem(
                HttpStatus.FORBIDDEN,
                "Access denied",
                "You do not have permission to access this resource."
        );
    }

    /**
     * Handles HTTP error responses returned by upstream Siscomex services.
     *
     * <p>Known upstream error fields are exposed as structured properties
     * without forwarding the raw response body.</p>
     *
     * @param exception the exception containing the upstream HTTP response
     * @return a response containing the mapped HTTP status and Problem Detail
     */
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ProblemDetail> handleUpstreamHttpError(
            RestClientResponseException exception
    ) {
        HttpStatus status = mapUpstreamStatus(exception.getStatusCode().value());
    
        ProblemDetail detail = problem(
                status,
                status == HttpStatus.UNPROCESSABLE_CONTENT
                        ? "Siscomex validation failed"
                        : "Upstream service error",
                "The customs service could not complete the request."
        );

        SiscomexErrorParser.parse(exception.getResponseBodyAsString())
                .ifPresent(error -> detail.setProperty("siscomex", error));

        return ResponseEntity.status(status).body(detail);
    }

    /**
     * Handles failures while establishing or maintaining communication with
     * an upstream Siscomex service.
     *
     * <p>Timeout failures are translated to 504 Gateway Timeout.
     * Other connection failures are translated to 502 Bad Gateway.</p>
     *
     * @param exception the exception raised during upstream communication
     * @return a response containing the appropriate gateway status and
     *         Problem Detail
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ProblemDetail> handleUpstreamConnectionError(
            ResourceAccessException exception
    ) {
        boolean timeout = isTimeout(exception);

        log.warn(
                "Upstream Siscomex communication failed. Failure type: {}",
                timeout ? "timeout" : "connection failure",
                exception
        );

        HttpStatus status = timeout
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.BAD_GATEWAY;

        ProblemDetail detail = problem(
                status,
                timeout
                        ? "Upstream service timeout"
                        : "Upstream service unavailable",
                timeout
                        ? "The customs service did not respond in time."
                        : "The customs service is currently unavailable."
        );

        return ResponseEntity.status(status).body(detail);
    }

    /**
     * Handles application-level request validation failures.
     *
     * @param exception the exception describing the invalid request
     * @return a 400 Problem Detail describing the validation failure
     */
    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(
            InvalidRequestException exception
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid request",
                "The request contains invalid parameters."
        );
    }

    /**
     * Handles unexpected application exceptions.
     *
     * <p>Internal exception details are intentionally excluded from the
     * client-facing response.</p>
     *
     * @param exception the unexpected exception
     * @return a 500 Problem Detail with a generic error description
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedError(Exception exception) {
        log.error(
                "Unexpected exception while processing the request.",
                exception
        );

        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred while processing the request."
        );
    }

    /**
     * Creates a standardized HTTP Problem Detail with an explicit title.
     *
     * @param status the HTTP status associated with the problem
     * @param title the human-readable problem title
     * @param detail the client-facing explanation of the problem
     * @return the configured Problem Detail
     */
    private ProblemDetail problem(
            HttpStatus status,
            String title,
            String detail
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }

    /**
     * Maps an upstream HTTP status to the status exposed by this service.
     *
     * <p>Statuses 400, 404, 409 and 422 are preserved. HTTP 429 is mapped
     * to 503 Service Unavailable. All remaining statuses are mapped to
     * 502 Bad Gateway.</p>
     *
     * @param upstreamStatus the HTTP status code returned by the upstream service
     * @return the corresponding HTTP status for the client response
     */
    private HttpStatus mapUpstreamStatus(int upstreamStatus) {
        if (upstreamStatus == 400 || upstreamStatus == 404
                || upstreamStatus == 409 || upstreamStatus == 422) {
            return HttpStatus.valueOf(upstreamStatus);
        }

        if (upstreamStatus == 429) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }

        return HttpStatus.BAD_GATEWAY;
    }

    /**
     * Determines whether an exception or any of its nested causes represents
     * a timeout.
     *
     * @param exception the exception to inspect
     * @return {@code true} if the exception chain contains a socket or
     *         general timeout exception; {@code false} otherwise
     */
    private boolean isTimeout(Throwable exception) {
        Throwable current = exception;

        while (current != null) {
            if (current instanceof SocketTimeoutException
                    || current instanceof TimeoutException) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
