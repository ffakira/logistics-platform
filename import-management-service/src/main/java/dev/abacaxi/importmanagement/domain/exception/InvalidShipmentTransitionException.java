package dev.abacaxi.importmanagement.domain.exception;

public class InvalidShipmentTransitionException extends RuntimeException {
    
    public InvalidShipmentTransitionException(String message) {
        super(message);
    }
}
