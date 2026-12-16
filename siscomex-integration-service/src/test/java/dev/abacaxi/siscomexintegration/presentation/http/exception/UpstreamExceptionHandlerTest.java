package dev.abacaxi.siscomexintegration.presentation.http.exception;

import dev.abacaxi.siscomexintegration.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.domain.exception.InvalidDeclarationTransitionException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UpstreamExceptionHandlerTest {

    private final UpstreamExceptionHandler handler =
            new UpstreamExceptionHandler();

    @Test
    void shouldReturnNotFoundForMissingDeclaration() {
        ProblemDetail result = handler.handleNotFound(
                new CustomsDeclarationNotFoundException(UUID.randomUUID())
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatus());
        assertEquals("Declaration not found", result.getTitle());
    }

    @Test
    void shouldReturnBadRequestForInvalidRequest() {
        ProblemDetail result = handler.handleInvalidRequest(
                new InvalidRequestException("Invalid input")
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), result.getStatus());
        assertEquals("Invalid request", result.getTitle());
        assertFalse(result.getDetail().contains("Invalid input"));
    }

    @Test
    void shouldMapUpstreamUnauthorizedToBadGateway() {
        var result = handler.handleUpstreamHttpError(
                HttpClientErrorException.create(
                        HttpStatus.UNAUTHORIZED,
                        "Unauthorized",
                        null,
                        "sensitive upstream response".getBytes(),
                        null
                )
        );

        assertEquals(HttpStatus.BAD_GATEWAY, result.getStatusCode());
        assertEquals(
                HttpStatus.BAD_GATEWAY.value(),
                result.getBody().getStatus()
        );
        assertFalse(result.getBody().getDetail()
                .contains("sensitive upstream response"));
    }

    @Test
    void shouldPreserveUpstreamNotFound() {
        var result = handler.handleUpstreamHttpError(
                HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        null,
                        new byte[0],
                        null
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    @Test
    void shouldMapUpstreamRateLimitToServiceUnavailable() {
        var result = handler.handleUpstreamHttpError(
                HttpClientErrorException.create(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Too Many Requests",
                        null,
                        new byte[0],
                        null
                )
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, result.getStatusCode());
    }

    @Test
    void shouldMapUpstreamServerErrorToBadGateway() {
        var result = handler.handleUpstreamHttpError(
                HttpServerErrorException.create(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Internal Server Error",
                        null,
                        new byte[0],
                        null
                )
        );

        assertEquals(HttpStatus.BAD_GATEWAY, result.getStatusCode());
    }

    @Test
    void shouldMapConnectionFailureToBadGateway() {
        var result = handler.handleUpstreamConnectionError(
                new ResourceAccessException("Connection refused")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, result.getStatusCode());
    }

    @Test
    void shouldMapSocketTimeoutToGatewayTimeout() {
        var result = handler.handleUpstreamConnectionError(
                new ResourceAccessException(
                        "Request timed out",
                        new SocketTimeoutException("Read timed out")
                )
        );

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, result.getStatusCode());
    }

    @Test
    void shouldReturnInternalServerErrorForUnexpectedException() {
        ProblemDetail result = handler.handleUnexpectedError(
                new RuntimeException("Sensitive internal implementation detail")
        );
    
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                result.getStatus()
        );
        assertEquals("Internal server error", result.getTitle());
        assertEquals(
                "An unexpected error occurred while processing the request.",
                result.getDetail()
        );
        assertFalse(result.getDetail()
                .contains("Sensitive internal implementation detail"));
    }

    @Test
    void shouldLogAndReturnInternalServerErrorForUnexpectedException() {
        ProblemDetail result = handler.handleUnexpectedError(
                new RuntimeException("Sensitive internal detail")
        );
    
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.getStatus());
        assertEquals("Internal server error", result.getTitle());
        assertFalse(result.getDetail().contains("Sensitive internal detail"));
    }
    
    @Test
    void shouldReturnBadGatewayForConnectionFailure() {
        var result = handler.handleUpstreamConnectionError(
                new ResourceAccessException("Connection refused")
        );
    
        assertEquals(HttpStatus.BAD_GATEWAY, result.getStatusCode());
        assertEquals(
                "Upstream service unavailable",
                result.getBody().getTitle()
        );
    }

    @Test
    void shouldReturnConflictForInvalidDeclarationTransition() {
        ProblemDetail result = handler.handleInvalidDeclarationTransition(
                new InvalidDeclarationTransitionException(
                        "Cannot transition declaration from CLEARED to PROCESSING"
                )
        );

        assertEquals(HttpStatus.CONFLICT.value(), result.getStatus());
        assertEquals("Invalid declaration transition", result.getTitle());
        assertFalse(result.getDetail().contains("CLEARED"));
        assertFalse(result.getDetail().contains("PROCESSING"));
    }
}
