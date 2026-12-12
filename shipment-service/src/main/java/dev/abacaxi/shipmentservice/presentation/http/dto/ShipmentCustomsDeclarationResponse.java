package dev.abacaxi.shipmentservice.presentation.http.dto;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.shipmentservice.domain.model.ShipmentCustomsDeclaration;

public record ShipmentCustomsDeclarationResponse(
        UUID id,
        UUID shipmentId,
        UUID declarationId,
        String declarationType,
        String declarationNumber,
        Instant createdAt
) {

    public static ShipmentCustomsDeclarationResponse from(
            ShipmentCustomsDeclaration association
    ) {
        return new ShipmentCustomsDeclarationResponse(
                association.id(),
                association.shipmentId(),
                association.declarationId(),
                association.declarationType(),
                association.declarationNumber(),
                association.createdAt()
        );
    }
}
