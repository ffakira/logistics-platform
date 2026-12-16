package dev.abacaxi.siscomexintegration.presentation.http.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

import dev.abacaxi.siscomexintegration.application.exception.CustomsDeclarationNotFoundException;

/** Maps application and upstream errors to HTTP responses. */
@RestControllerAdvice
public class UpstreamExceptionHandler {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> handleRestClientResponseException(
            RestClientResponseException exception
    ) {
        MediaType contentType = exception.getResponseHeaders() == null
                ? null
                : exception.getResponseHeaders().getContentType();

        MediaType responseType = contentType == null
                ? MediaType.TEXT_PLAIN
                : contentType;

        return ResponseEntity.status(exception.getStatusCode())
                .header(HttpHeaders.CONTENT_TYPE, responseType.toString())
                .body(exception.getResponseBodyAsString());
    }

    @ExceptionHandler(CustomsDeclarationNotFoundException.class)
    public ResponseEntity<String> handleNotFound(
            CustomsDeclarationNotFoundException exception
    ) {
        return ResponseEntity.status(404)
                .body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }
}
