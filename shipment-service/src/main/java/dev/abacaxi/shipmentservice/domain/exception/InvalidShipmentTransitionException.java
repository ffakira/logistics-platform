package dev.abacaxi.shipmentservice.domain.exception;

public class InvalidShipmentTransitionException extends RuntimeException {
    
    public InvalidShipmentTransitionException(String message) {
        super(message);
    }
}
