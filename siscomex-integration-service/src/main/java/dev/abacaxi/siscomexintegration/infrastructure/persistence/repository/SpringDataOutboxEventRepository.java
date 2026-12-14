package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;

public interface SpringDataOutboxEventRepository
        extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();

    @Modifying
    @Query(value = """
            WITH candidates AS (
                SELECT id
                FROM customs.outbox_events
                WHERE published_at IS NULL
                  AND (
                      claimed_until IS NULL
                      OR claimed_until < :now
                  )
                ORDER BY created_at ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
            )
            UPDATE customs.outbox_events event
            SET claim_id = :claimId,
                claimed_until = :claimedUntil
            FROM candidates
            WHERE event.id = candidates.id
            RETURNING event.id
            """, nativeQuery = true)
    List<UUID> claimPendingEvents(
            @Param("claimId") UUID claimId,
            @Param("now") Instant now,
            @Param("claimedUntil") Instant claimedUntil,
            @Param("batchSize") int batchSize
    );
}
