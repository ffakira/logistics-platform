package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record TrackingEvent(
        UUID id,
        ShipmentStatus eventType,
        String description,
        String location,
        String countryCode,
        TrackingEventSource source,
        String externalEventId,
        Instant occurredAt,
        Instant recordedAt
) {

    public TrackingEvent {
        if (id == null) {
            throw new IllegalArgumentException("Event ID is required");
        }

        if (eventType == null) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }

        if (source == null) {
            throw new IllegalArgumentException("Event source is required");
        }

        if (occurredAt == null || recordedAt == null) {
            throw new IllegalArgumentException("Event timestamps are required");
        }
    }

    public static TrackingEvent accepted(
            String description,
            Instant occurredAt
    ) {
        return new TrackingEvent(
                UUID.randomUUID(),
                ShipmentStatus.ACCEPTED,
                description,
                null,
                null,
                TrackingEventSource.CARRIER,
                null,
                occurredAt,
                Instant.now()
        );
    }
}
