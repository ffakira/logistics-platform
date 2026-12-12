package dev.abacaxi.shipmentservice.application.service;

public class ShipmentNotFoundException extends RuntimeException {

    public ShipmentNotFoundException(String trackingNumber) {
        super("Shipment not found: " + trackingNumber);
    }
}
