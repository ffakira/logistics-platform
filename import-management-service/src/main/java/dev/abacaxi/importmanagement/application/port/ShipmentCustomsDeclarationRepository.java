package dev.abacaxi.importmanagement.application.port;

import java.util.List;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;

public interface ShipmentCustomsDeclarationRepository {

    ShipmentCustomsDeclaration save(
            UUID shipmentId,
            UUID declarationId,
            String declarationType,
            String declarationNumber
    );

    List<ShipmentCustomsDeclaration> findByShipmentId(UUID shipmentId);

    List<ShipmentCustomsDeclaration> findByDeclarationId(UUID declarationId);
}
