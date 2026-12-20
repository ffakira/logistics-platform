package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.model.CustomsEvent;
import dev.abacaxi.importmanagement.application.port.in.ReceiveCustomsEventUseCase;
import dev.abacaxi.importmanagement.application.port.out.CustomsEventStore;
import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;

@Service
public class ReceiveCustomsEventService implements ReceiveCustomsEventUseCase {

    private final ImportOperationRepository operations;
    private final CustomsEventStore customsEvents;

    public ReceiveCustomsEventService(
            ImportOperationRepository operations,
            CustomsEventStore customsEvents
    ) {
        this.operations = operations;
        this.customsEvents = customsEvents;
    }

    @Override
    @Transactional
    public boolean receive(CustomsEvent event) {
        validate(event);

        if (customsEvents.exists(event.eventId())) {
            return false;
        }

        var matchingOperations = operations.findAllByDeclarationNumber(
                event.declarationNumber().trim()
        );

        if (matchingOperations.isEmpty()) {
            throw new IllegalStateException(
                    "No import operation is associated with DUIMP "
                            + event.declarationNumber()
            );
        }

        if (matchingOperations.size() > 1) {
            throw new IllegalStateException(
                    "Multiple import operations are associated with DUIMP "
                            + event.declarationNumber()
            );
        }

        var operation = matchingOperations.getFirst();

        return customsEvents.insertIfAbsent(
                event.eventId(),
                operation.getId(),
                event.eventType(),
                event.declarationId(),
                event.declarationNumber().trim(),
                event.declarationVersion(),
                event.status(),
                event.occurredAt(),
                event.payloadJson(),
                Instant.now()
        );
    }

    private void validate(CustomsEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Customs event is required");
        }

        if (event.eventId() == null) {
            throw new IllegalArgumentException("Customs event ID is required");
        }

        if (event.declarationId() == null) {
            throw new IllegalArgumentException("Declaration ID is required");
        }

        if (isBlank(event.eventType())) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (isBlank(event.declarationNumber())) {
            throw new IllegalArgumentException("Declaration number is required");
        }

        if (isBlank(event.payloadJson())) {
            throw new IllegalArgumentException("Event payload is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
