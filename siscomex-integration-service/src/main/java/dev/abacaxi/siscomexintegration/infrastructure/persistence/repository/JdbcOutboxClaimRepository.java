package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOutboxClaimRepository {

    private static final String CLAIM_SQL = """
            WITH candidates AS (
                SELECT id
                FROM customs.outbox_events
                WHERE published_at IS NULL
                  AND (
                      claimed_until IS NULL
                      OR claimed_until <= ?
                  )
                ORDER BY created_at ASC
                LIMIT ?
                FOR UPDATE SKIP LOCKED
            )
            UPDATE customs.outbox_events AS event
            SET claim_id = ?,
                claimed_until = ?
            FROM candidates
            WHERE event.id = candidates.id
            RETURNING event.id
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcOutboxClaimRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UUID> claim(
            UUID claimId,
            Instant now,
            Instant claimedUntil,
            int batchSize
    ) {
        return jdbcTemplate.query(
                CLAIM_SQL,
                (resultSet, rowNumber) ->
                        resultSet.getObject("id", UUID.class),
                Timestamp.from(now),
                batchSize,
                claimId,
                Timestamp.from(claimedUntil)
        );
    }

    public boolean markPublished(
            UUID eventId,
            UUID claimId,
            Instant publishedAt
    ) {
        int updated = jdbcTemplate.update(
                """
                UPDATE customs.outbox_events
                SET published_at = ?,
                    claim_id = NULL,
                    claimed_until = NULL
                WHERE id = ?
                  AND claim_id = ?
                  AND published_at IS NULL
                """,
                Timestamp.from(publishedAt),
                eventId,
                claimId
        );

        return updated == 1;
    }

    public boolean releaseClaim(UUID eventId, UUID claimId) {
        int updated = jdbcTemplate.update(
                """
                UPDATE customs.outbox_events
                SET claim_id = NULL,
                    claimed_until = NULL
                WHERE id = ?
                  AND claim_id = ?
                  AND published_at IS NULL
                """,
                eventId,
                claimId
        );

        return updated == 1;
    }
}
