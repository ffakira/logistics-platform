package dev.abacaxi.siscomexintegration.application.event;

import java.time.Instant;
import java.util.UUID;

public record DuimpStatusNotificationReceived(
        UUID eventId,
        String declarationNumber,
        String version,
        String siscomexStatus,
        String occurredAt,
        Instant receivedAt
) {
}
