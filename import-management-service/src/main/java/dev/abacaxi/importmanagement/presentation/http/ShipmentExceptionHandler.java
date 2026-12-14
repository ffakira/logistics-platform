package dev.abacaxi.importmanagement.presentation.http;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import dev.abacaxi.importmanagement.application.service.CustomsDeclarationNotFoundException;
import dev.abacaxi.importmanagement.application.service.CustomsServiceUnavailableException;
import dev.abacaxi.importmanagement.application.service.ShipmentAlreadyExistsException;
import dev.abacaxi.importmanagement.application.service.ShipmentCustomsDeclarationAlreadyAssociatedException;
import dev.abacaxi.importmanagement.application.service.ShipmentNotFoundException;

@RestControllerAdvice
public class ShipmentExceptionHandler {

    @ExceptionHandler(ShipmentAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateShipment(
            ShipmentAlreadyExistsException exception
    ) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({
            ShipmentNotFoundException.class,
            CustomsDeclarationNotFoundException.class
    })
    public ResponseEntity<Map<String, String>> handleNotFound(
            RuntimeException exception
    ) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ShipmentCustomsDeclarationAlreadyAssociatedException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateAssociation(
            ShipmentCustomsDeclarationAlreadyAssociatedException exception
    ) {
        return response(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(CustomsServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleCustomsServiceUnavailable(
            CustomsServiceUnavailableException exception
    ) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    private ResponseEntity<Map<String, String>> response(
            HttpStatus status,
            String message
    ) {
        return ResponseEntity
                .status(status)
                .body(Map.of("message", message));
    }
}
