package dev.abacaxi.importmanagement.application.event;

import java.time.Instant;
import java.util.UUID;

public record CustomsDeclarationStatusChanged(
        UUID eventId,
        UUID declarationId,
        String declarationNumber,
        String declarationType,
        String previousStatus,
        String currentStatus,
        String siscomexStatus,
        String siscomexVersion,
        String occurredAt,
        Instant receivedAt
) {
    public CustomsDeclarationStatusChanged {
        if (eventId == null || declarationId == null) {
            throw new IllegalArgumentException("Event and declaration IDs are required");
        }

        if (declarationNumber == null || declarationNumber.isBlank()
                || declarationType == null || declarationType.isBlank()) {
            throw new IllegalArgumentException("Declaration identity is required");
        }

        if (previousStatus == null || currentStatus == null || receivedAt == null) {
            throw new IllegalArgumentException("Status transition and received timestamp are required");
        }
    }
}
