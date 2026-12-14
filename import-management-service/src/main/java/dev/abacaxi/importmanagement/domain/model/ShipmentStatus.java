package dev.abacaxi.importmanagement.domain.model;

public enum ShipmentStatus {
    ACCEPTED,
    IN_TRANSIT,
    CUSTOMS_CLEARANCE,
    OUT_FOR_DELIVERY,
    DELIVERED,
    EXCEPTION,
    DELIVERY_FAILED,
    RETURN_TO_SENDER
}
