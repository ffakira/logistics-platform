package dev.abacaxi.shipmentservice.application.service;

public class ShipmentAlreadyExistsException extends RuntimeException {

    public ShipmentAlreadyExistsException(String trackingNumber) {
        super("Shipment already exists with tracking number: " + trackingNumber);
    }
}
