package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.flywaydb.core.Flyway;

@Testcontainers
class JdbcOutboxClaimRepositoryIntegrationTest {

    @Container
    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18-alpine");

    private static JdbcTemplate jdbcTemplate;

    private JdbcOutboxClaimRepository repository;

    @BeforeAll
    static void migrateDatabase() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        dataSource.setUrl(POSTGRES.getJdbcUrl());
        dataSource.setUsername(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());

        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute(
                "TRUNCATE TABLE customs.outbox_events"
        );

        repository = new JdbcOutboxClaimRepository(jdbcTemplate);
    }

    @Test
    void shouldClaimUnclaimedEvents() {
        Instant now = Instant.now();

        UUID firstId = insertEvent(now.minusSeconds(20), null, null);
        UUID secondId = insertEvent(now.minusSeconds(10), null, null);

        UUID claimId = UUID.randomUUID();

        List<UUID> claimed = repository.claim(
                claimId,
                now,
                now.plusSeconds(60),
                10
        );

        assertEquals(Set.of(firstId, secondId), Set.copyOf(claimed));

        assertClaimOwnership(firstId, claimId);
        assertClaimOwnership(secondId, claimId);
    }

    @Test
    void shouldNotClaimEventsWithActiveLease() {
        Instant now = Instant.now();

        UUID eventId = insertEvent(
                now.minusSeconds(10),
                UUID.randomUUID(),
                now.plusSeconds(60)
        );

        List<UUID> claimed = repository.claim(
                UUID.randomUUID(),
                now,
                now.plusSeconds(60),
                10
        );

        assertTrue(claimed.isEmpty());
        assertClaimExists(eventId);
    }

    @Test
    void shouldReclaimEventsWithExpiredLease() {
        Instant now = Instant.now();

        UUID previousClaimId = UUID.randomUUID();
        UUID newClaimId = UUID.randomUUID();

        UUID eventId = insertEvent(
                now.minusSeconds(10),
                previousClaimId,
                now.minusSeconds(1)
        );

        List<UUID> claimed = repository.claim(
                newClaimId,
                now,
                now.plusSeconds(60),
                10
        );

        assertEquals(List.of(eventId), claimed);
        assertClaimOwnership(eventId, newClaimId);
    }

    @Test
    void shouldNotClaimAlreadyPublishedEvents() {
        Instant now = Instant.now();

        UUID eventId = insertEvent(
                now.minusSeconds(10),
                null,
                null
        );

        jdbcTemplate.update(
                """
                UPDATE customs.outbox_events
                SET published_at = ?
                WHERE id = ?
                """,
                Timestamp.from(now.minusSeconds(1)),
                eventId
        );

        List<UUID> claimed = repository.claim(
                UUID.randomUUID(),
                now,
                now.plusSeconds(60),
                10
        );

        assertTrue(claimed.isEmpty());
    }

    @Test
    void shouldMarkPublishedOnlyForCurrentClaimOwner() {
        Instant now = Instant.now();

        UUID eventId = insertEvent(now, null, null);
        UUID claimId = UUID.randomUUID();

        repository.claim(
                claimId,
                now,
                now.plusSeconds(60),
                10
        );

        assertFalse(repository.markPublished(
                eventId,
                UUID.randomUUID(),
                now.plusSeconds(1)
        ));

        assertTrue(repository.markPublished(
                eventId,
                claimId,
                now.plusSeconds(1)
        ));

        assertPublished(eventId);
        assertClaimCleared(eventId);
    }

    @Test
    void shouldReleaseClaimOnlyForCurrentClaimOwner() {
        Instant now = Instant.now();

        UUID eventId = insertEvent(now, null, null);
        UUID claimId = UUID.randomUUID();

        repository.claim(
                claimId,
                now,
                now.plusSeconds(60),
                10
        );

        assertFalse(repository.releaseClaim(
                eventId,
                UUID.randomUUID()
        ));

        assertClaimOwnership(eventId, claimId);

        assertTrue(repository.releaseClaim(eventId, claimId));

        assertClaimCleared(eventId);
    }

    @Test
    void shouldPreventConcurrentWorkersFromClaimingSameEvents()
            throws Exception {

        Instant now = Instant.now();

        for (int i = 0; i < 10; i++) {
            insertEvent(now.plusMillis(i), null, null);
        }

        UUID firstClaimId = UUID.randomUUID();
        UUID secondClaimId = UUID.randomUUID();

        CyclicBarrier barrier = new CyclicBarrier(2);

        try (var executor = Executors.newFixedThreadPool(2)) {

            var firstWorker = executor.submit(() -> {
                barrier.await();

                return repository.claim(
                        firstClaimId,
                        now,
                        now.plusSeconds(60),
                        5
                );
            });

            var secondWorker = executor.submit(() -> {
                barrier.await();

                return repository.claim(
                        secondClaimId,
                        now,
                        now.plusSeconds(60),
                        5
                );
            });

            List<UUID> firstBatch = firstWorker.get(10, TimeUnit.SECONDS);
            List<UUID> secondBatch = secondWorker.get(10, TimeUnit.SECONDS);

            Set<UUID> allClaimed = new HashSet<>(firstBatch);

            allClaimed.addAll(secondBatch);

            assertEquals(5, firstBatch.size());
            assertEquals(5, secondBatch.size());
            assertEquals(10, allClaimed.size());

            assertNotEquals(
                    Set.copyOf(firstBatch),
                    Set.copyOf(secondBatch)
            );
        }
    }

    private UUID insertEvent(
            Instant createdAt,
            UUID claimId,
            Instant claimedUntil
    ) {
        UUID id = UUID.randomUUID();

        jdbcTemplate.update(
                """
                INSERT INTO customs.outbox_events (
                    id,
                    aggregate_id,
                    topic,
                    message_key,
                    payload,
                    created_at,
                    claim_id,
                    claimed_until
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                id,
                UUID.randomUUID(),
                "customs.test.events",
                UUID.randomUUID().toString(),
                "{\"event\":\"test\"}",
                Timestamp.from(createdAt),
                claimId,
                claimedUntil == null ? null : Timestamp.from(claimedUntil)
        );

        return id;
    }

    private void assertClaimOwnership(UUID eventId, UUID claimId) {
        UUID actualClaimId = jdbcTemplate.queryForObject(
                """
                SELECT claim_id
                FROM customs.outbox_events
                WHERE id = ?
                """,
                UUID.class,
                eventId
        );

        assertEquals(claimId, actualClaimId);
    }

    private void assertClaimExists(UUID eventId) {
        UUID actualClaimId = jdbcTemplate.queryForObject(
                """
                SELECT claim_id
                FROM customs.outbox_events
                WHERE id = ?
                """,
                UUID.class,
                eventId
        );

        assertTrue(actualClaimId != null);
    }

    private void assertClaimCleared(UUID eventId) {
        Boolean cleared = jdbcTemplate.queryForObject(
                """
                SELECT claim_id IS NULL AND claimed_until IS NULL
                FROM customs.outbox_events
                WHERE id = ?
                """,
                Boolean.class,
                eventId
        );

        assertTrue(Boolean.TRUE.equals(cleared));
    }

    private void assertPublished(UUID eventId) {
        Boolean published = jdbcTemplate.queryForObject(
                """
                SELECT published_at IS NOT NULL
                FROM customs.outbox_events
                WHERE id = ?
                """,
                Boolean.class,
                eventId
        );

        assertTrue(Boolean.TRUE.equals(published));
    }
}
