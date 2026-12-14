package dev.abacaxi.importmanagement.application.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a DUIMP status notification received from Siscomex.
 *
 * @param eventId stable identifier used to deduplicate notifications
 * @param declarationNumber DUIMP number associated with the notification
 * @param version DUIMP version reported by Siscomex
 * @param siscomexStatus external status reported by Siscomex
 * @param occurredAt timestamp reported by Siscomex
 * @param receivedAt timestamp when the integration service received the notification
 */
public record DuimpStatusNotificationReceived(
        UUID eventId,
        String declarationNumber,
        String version,
        String siscomexStatus,
        Instant occurredAt,
        Instant receivedAt
) {
    public DuimpStatusNotificationReceived {
        if (eventId == null || receivedAt == null) {
            throw new IllegalArgumentException("Event ID and received timestamp are required");
        }

        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        if (siscomexStatus == null || siscomexStatus.isBlank()) {
            throw new IllegalArgumentException("Siscomex status is required");
        }
    }
}
