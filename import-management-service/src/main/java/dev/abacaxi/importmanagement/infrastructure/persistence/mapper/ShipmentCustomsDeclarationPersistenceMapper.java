package dev.abacaxi.importmanagement.infrastructure.persistence.mapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentCustomsDeclarationEntity;

@Component
public class ShipmentCustomsDeclarationPersistenceMapper {

    public ShipmentCustomsDeclarationEntity toEntity(
            UUID shipmentId,
            UUID declarationId,
            String declarationType,
            String declarationNumber
    ) {
        ShipmentCustomsDeclarationEntity entity =
                new ShipmentCustomsDeclarationEntity();

        entity.setId(UUID.randomUUID());
        entity.setShipmentId(shipmentId);
        entity.setDeclarationId(declarationId);
        entity.setDeclarationType(declarationType);
        entity.setDeclarationNumber(declarationNumber);
        entity.setCreatedAt(Instant.now());

        return entity;
    }

    public ShipmentCustomsDeclaration toDomain(
            ShipmentCustomsDeclarationEntity entity
    ) {
        return new ShipmentCustomsDeclaration(
                entity.getId(),
                entity.getShipmentId(),
                entity.getDeclarationId(),
                entity.getDeclarationType(),
                entity.getDeclarationNumber(),
                entity.getCreatedAt()
        );
    }
}
