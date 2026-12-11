package dev.abacaxi.shipmentservice.infrastructure.persistence.entity.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.shipmentservice.infrastructure.persistence.entity.ShipmentEntity;

public interface SpringDataShipmentRepository
        extends JpaRepository<ShipmentEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = {"addresses", "trackingEvents"})
    Optional<ShipmentEntity> findById(UUID id);

    @EntityGraph(attributePaths = {"addresses", "trackingEvents"})
    Optional<ShipmentEntity> findByTrackingNumber(String trackingNumber);
}
