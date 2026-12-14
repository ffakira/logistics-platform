package dev.abacaxi.importmanagement.infrastructure.persistence.entity.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentCustomsDeclarationEntity;

public interface SpringDataShipmentCustomsDeclarationRepository
        extends JpaRepository<ShipmentCustomsDeclarationEntity, UUID> {

    List<ShipmentCustomsDeclarationEntity>
            findAllByShipmentIdOrderByCreatedAtAscIdAsc(UUID shipmentId);

    List<ShipmentCustomsDeclarationEntity>
            findAllByDeclarationIdOrderByCreatedAtAscIdAsc(UUID declarationId);
}
