package dev.abacaxi.importmanagement.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface CustomsEventStore {

    boolean exists(UUID eventId);

    boolean insertIfAbsent(
            UUID eventId,
            UUID operationId,
            String eventType,
            UUID declarationId,
            String declarationNumber,
            String declarationVersion,
            String status,
            Instant occurredAt,
            String payloadJson,
            Instant receivedAt
    );
}
