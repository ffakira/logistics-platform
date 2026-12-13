package dev.abacaxi.customservices.infrastructure.messaging;

import java.util.List;
import java.util.UUID;

import dev.abacaxi.customservices.infrastructure.persistence.entity.OutboxEventEntity;

public record ClaimedOutboxBatch(
        UUID claimId,
        List<OutboxEventEntity> events
) {
    public ClaimedOutboxBatch {
        events = List.copyOf(events);
    }
}
