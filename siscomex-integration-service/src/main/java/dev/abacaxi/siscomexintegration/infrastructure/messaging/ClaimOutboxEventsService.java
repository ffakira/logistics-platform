package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.JdbcOutboxClaimRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;

@Service
public class ClaimOutboxEventsService {

    private static final int BATCH_SIZE = 10;
    private static final Duration CLAIM_DURATION = Duration.ofSeconds(60);

    private final JdbcOutboxClaimRepository claimRepository;
    private final SpringDataOutboxEventRepository eventRepository;

    public ClaimOutboxEventsService(
            JdbcOutboxClaimRepository claimRepository,
            SpringDataOutboxEventRepository eventRepository
    ) {
        this.claimRepository = claimRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public ClaimedOutboxBatch claimNextBatch() {
        Instant now = Instant.now();
        UUID claimId = UUID.randomUUID();

        List<UUID> eventIds = claimRepository.claim(
                claimId,
                now,
                now.plus(CLAIM_DURATION),
                BATCH_SIZE
        );

        if (eventIds.isEmpty()) {
            return new ClaimedOutboxBatch(claimId, List.of());
        }

        Map<UUID, OutboxEventEntity> eventsById =
                eventRepository.findAllById(eventIds)
                        .stream()
                        .collect(Collectors.toMap(
                                OutboxEventEntity::getId,
                                Function.identity()
                        ));

        List<OutboxEventEntity> events = eventIds.stream()
                .map(id -> {
                    OutboxEventEntity event = eventsById.get(id);

                    if (event == null) {
                        throw new IllegalStateException(
                                "Claimed outbox event not found: " + id
                        );
                    }

                    return event;
                })
                .toList();

        return new ClaimedOutboxBatch(claimId, events);
    }

    @Transactional
    public boolean markPublished(UUID eventId, UUID claimId) {
        return claimRepository.markPublished(
                eventId,
                claimId,
                Instant.now()
        );
    }

    @Transactional
    public boolean releaseClaim(UUID eventId, UUID claimId) {
        return claimRepository.releaseClaim(eventId, claimId);
    }
}
