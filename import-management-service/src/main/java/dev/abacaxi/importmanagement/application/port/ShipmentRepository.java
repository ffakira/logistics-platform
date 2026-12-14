package dev.abacaxi.importmanagement.application.port;

import java.util.Optional;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.Shipment;

public interface ShipmentRepository {

    Shipment save(Shipment shipment);

    Optional<Shipment> findById(UUID id);

    Optional<Shipment> findByTrackingNumber(String trackingNumber);
}
