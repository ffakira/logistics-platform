package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.event.CustomsDeclarationStatusChanged;
import dev.abacaxi.importmanagement.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.application.port.ShipmentRepository;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;

@Service
public class ProcessCustomsDeclarationStatusChangedService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentCustomsDeclarationRepository associationRepository;

    public ProcessCustomsDeclarationStatusChangedService(
            ShipmentRepository shipmentRepository,
            ShipmentCustomsDeclarationRepository associationRepository
    ) {
        this.shipmentRepository = shipmentRepository;
        this.associationRepository = associationRepository;
    }

    @Transactional
    public int execute(CustomsDeclarationStatusChanged event) {
        var associations = associationRepository.findByDeclarationId(
                event.declarationId()
        );

        int updatedShipments = 0;

        for (ShipmentCustomsDeclaration association : associations) {
            Shipment shipment = shipmentRepository.findById(association.shipmentId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Shipment not found for customs declaration association: "
                                    + association.shipmentId()
                    ));

            String description = buildDescription(event);

            boolean recorded = shipment.recordCustomsDeclarationStatusChange(
                    description,
                    event.eventId().toString(),
                    resolveOccurredAt(event)
            );

            if (recorded) {
                shipmentRepository.save(shipment);
                updatedShipments++;
            }
        }

        return updatedShipments;
    }

    private String buildDescription(CustomsDeclarationStatusChanged event) {
        return "Customs declaration "
                + event.declarationType()
                + " "
                + event.declarationNumber()
                + " status changed from "
                + event.previousStatus()
                + " to "
                + event.currentStatus()
                + " (Siscomex status: "
                + event.siscomexStatus()
                + ").";
    }

    private Instant resolveOccurredAt(CustomsDeclarationStatusChanged event) {
        if (event.occurredAt() == null || event.occurredAt().isBlank()) {
            return event.receivedAt();
        }

        try {
            return Instant.parse(event.occurredAt());
        } catch (DateTimeParseException ignored) {
            // Try an ISO-8601 timestamp with an explicit offset.
        }

        try {
            return OffsetDateTime.parse(event.occurredAt()).toInstant();
        } catch (DateTimeParseException ignored) {
            // Siscomex timestamp format is not guaranteed to be ISO-8601.
        }

        return event.receivedAt();
    }
}
