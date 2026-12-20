package dev.abacaxi.importmanagement.application.model;

import java.time.Instant;
import java.util.UUID;

public record CustomsEvent(
        UUID eventId,
        String eventType,
        UUID declarationId,
        String declarationNumber,
        String declarationVersion,
        String status,
        Instant occurredAt,
        String payloadJson
) {
}
