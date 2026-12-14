package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ShipmentCustomsDeclaration(
        UUID id,
        UUID shipmentId,
        UUID declarationId,
        String declarationType,
        String declarationNumber,
        Instant createdAt
) {
}
