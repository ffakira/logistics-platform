package dev.abacaxi.shipmentservice.application.port;

import java.util.Optional;
import java.util.UUID;

import dev.abacaxi.shipmentservice.domain.model.Shipment;

public interface ShipmentRepository {

    Shipment save(Shipment shipment);

    Optional<Shipment> findById(UUID id);

    Optional<Shipment> findByTrackingNumber(String trackingNumber);
}
