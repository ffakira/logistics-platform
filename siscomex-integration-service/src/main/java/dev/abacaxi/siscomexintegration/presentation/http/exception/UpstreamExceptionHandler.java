package dev.abacaxi.siscomexintegration.presentation.http.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class UpstreamExceptionHandler {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> handleRestClientResponseException(
            RestClientResponseException exception
    ) {
        return ResponseEntity
                .status(exception.getStatusCode())
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(exception.getResponseBodyAsString());
    }
}
