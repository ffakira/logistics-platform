package dev.abacaxi.shipmentservice.application.port;

import java.util.UUID;

import dev.abacaxi.shipmentservice.domain.model.ShipmentCustomsDeclaration;

public interface ShipmentCustomsDeclarationRepository {

    ShipmentCustomsDeclaration save(
            UUID shipmentId,
            UUID declarationId,
            String declarationType,
            String declarationNumber
    );
}
