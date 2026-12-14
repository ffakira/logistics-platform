package dev.abacaxi.importmanagement.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import dev.abacaxi.importmanagement.application.port.CustomsDeclarationLookup;
import dev.abacaxi.importmanagement.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.application.port.ShipmentRepository;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;

@Service
public class AssociateCustomsDeclarationService {

    private final ShipmentRepository shipmentRepository;
    private final CustomsDeclarationLookup customsDeclarationLookup;
    private final ShipmentCustomsDeclarationRepository associationRepository;

    public AssociateCustomsDeclarationService(
            ShipmentRepository shipmentRepository,
            CustomsDeclarationLookup customsDeclarationLookup,
            ShipmentCustomsDeclarationRepository associationRepository
    ) {
        this.shipmentRepository = shipmentRepository;
        this.customsDeclarationLookup = customsDeclarationLookup;
        this.associationRepository = associationRepository;
    }

    public ShipmentCustomsDeclaration execute(
            String trackingNumber,
            UUID declarationId
    ) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException(trackingNumber));

        CustomsDeclarationLookup.CustomsDeclarationReference declaration =
                customsDeclarationLookup.findById(declarationId);

        return associationRepository.save(
                shipment.getId(),
                declaration.id(),
                declaration.type(),
                declaration.declarationNumber()
        );
    }
}
