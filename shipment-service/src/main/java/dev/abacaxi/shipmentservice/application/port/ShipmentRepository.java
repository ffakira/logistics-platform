package dev.abacaxi.shipmentservice.application.port;

import dev.abacaxi.shipmentservice.domain.model.Shipment;

import java.util.Optional;

public interface ShipmentRepository {

    Shipment save(Shipment shipment);

    Optional<Shipment> findByTrackingNumber(String trackingNumber);
}
