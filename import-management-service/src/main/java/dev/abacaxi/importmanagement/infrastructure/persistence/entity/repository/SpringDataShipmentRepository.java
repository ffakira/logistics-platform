package dev.abacaxi.importmanagement.infrastructure.persistence.entity.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentEntity;

public interface SpringDataShipmentRepository
        extends JpaRepository<ShipmentEntity, UUID> {

    Optional<ShipmentEntity> findByTrackingNumber(String trackingNumber);
}
