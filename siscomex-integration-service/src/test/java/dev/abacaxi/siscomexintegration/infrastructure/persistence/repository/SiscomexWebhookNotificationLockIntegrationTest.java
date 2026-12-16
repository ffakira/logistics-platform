package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;

@DataJpaTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SiscomexWebhookNotificationLockIntegrationTest {

    private static final Duration LOCK_TIMEOUT = Duration.ofSeconds(10);

    @Container
    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private SpringDataSiscomexWebhookNotificationRepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        transactionTemplate = new TransactionTemplate(transactionManager);

        transactionTemplate.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRED
        );

        jdbcTemplate.execute(
                "TRUNCATE TABLE customs.siscomex_webhook_notifications"
        );
    }

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("siscomex.base-url", () -> "https://localhost");
        registry.add("siscomex.client-id", () -> "test-client");
        registry.add("siscomex.client-secret", () -> "test-secret");

        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES::getDriverClassName);
    }

    @Test
    void shouldBlockConcurrentTransactionUntilNotificationIsProcessed()
            throws Exception {

        UUID notificationId = UUID.randomUUID();

        insertNotification(notificationId);

        CountDownLatch firstLockAcquired = new CountDownLatch(1);
        CountDownLatch releaseFirstTransaction = new CountDownLatch(1);
        CountDownLatch secondTransactionStarted = new CountDownLatch(1);

        AtomicInteger secondBackendPid = new AtomicInteger();

        try (var executor = Executors.newFixedThreadPool(2)) {

            Future<?> firstWorker = executor.submit(() ->
                    transactionTemplate.executeWithoutResult(status -> {

                        SiscomexWebhookNotificationEntity notification =
                                repository.findByIdForUpdate(notificationId)
                                        .orElseThrow();

                        assertEquals(
                                SiscomexWebhookNotificationStatus.RECEIVED,
                                notification.getStatus()
                        );

                        firstLockAcquired.countDown();

                        try {
                            if (!releaseFirstTransaction.await(
                                    LOCK_TIMEOUT.toSeconds(),
                                    TimeUnit.SECONDS
                            )) {
                                throw new IllegalStateException(
                                        "Timed out waiting to release first transaction"
                                );
                            }
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(
                                    "First transaction was interrupted",
                                    exception
                            );
                        }

                        notification.markProcessed();
                        repository.save(notification);
                    })
            );

            assertTrue(
                    firstLockAcquired.await(
                            LOCK_TIMEOUT.toSeconds(),
                            TimeUnit.SECONDS
                    ),
                    "First transaction did not acquire the row lock"
            );

            Future<SiscomexWebhookNotificationStatus> secondWorker =
                    executor.submit(() ->
                            transactionTemplate.execute(status -> {

                                Number backendPid = (Number) entityManager
                                        .createNativeQuery(
                                                "SELECT pg_backend_pid()"
                                        )
                                        .getSingleResult();

                                secondBackendPid.set(
                                        backendPid.intValue()
                                );

                                secondTransactionStarted.countDown();

                                SiscomexWebhookNotificationEntity notification =
                                        repository.findByIdForUpdate(notificationId)
                                                .orElseThrow();

                                return notification.getStatus();
                            })
                    );

            try {
                assertTrue(
                        secondTransactionStarted.await(
                                LOCK_TIMEOUT.toSeconds(),
                                TimeUnit.SECONDS
                        ),
                        "Second transaction did not start"
                );

                assertTrue(
                        awaitDatabaseLockWait(
                                secondBackendPid.get(),
                                LOCK_TIMEOUT
                        ),
                        "Second transaction did not wait for the row lock"
                );

                assertFalse(
                        secondWorker.isDone(),
                        "Second transaction unexpectedly completed while the first held the lock"
                );

            } finally {
                releaseFirstTransaction.countDown();
            }

            firstWorker.get(
                    LOCK_TIMEOUT.toSeconds(),
                    TimeUnit.SECONDS
            );

            SiscomexWebhookNotificationStatus secondStatus =
                    secondWorker.get(
                            LOCK_TIMEOUT.toSeconds(),
                            TimeUnit.SECONDS
                    );

            assertEquals(
                    SiscomexWebhookNotificationStatus.PROCESSED,
                    secondStatus
            );
        }

        SiscomexWebhookNotificationEntity persisted =
                transactionTemplate.execute(status ->
                        repository.findById(notificationId).orElseThrow()
                );

        assertNotNull(persisted);

        assertEquals(
                SiscomexWebhookNotificationStatus.PROCESSED,
                persisted.getStatus()
        );

        assertNotNull(persisted.getProcessedAt());
    }

    private void insertNotification(UUID notificationId) {
        transactionTemplate.executeWithoutResult(status ->
                repository.save(
                        new SiscomexWebhookNotificationEntity(
                                notificationId,
                                "dimp-situacao-import",
                                UUID.randomUUID().toString().replace("-", "")
                                        .substring(0, 32),
                                "{}",
                                Instant.now()
                        )
                )
        );
    }

    private boolean awaitDatabaseLockWait(
            int backendPid,
            Duration timeout
    ) throws InterruptedException {

        assertTrue(backendPid > 0, "Invalid PostgreSQL backend PID");

        long deadline = System.nanoTime() + timeout.toNanos();

        while (System.nanoTime() < deadline) {

            Boolean waiting = jdbcTemplate.queryForObject(
                    """
                    SELECT EXISTS (
                        SELECT 1
                        FROM pg_stat_activity
                        WHERE pid = ?
                          AND wait_event_type = 'Lock'
                    )
                    """,
                    Boolean.class,
                    backendPid
            );

            if (Boolean.TRUE.equals(waiting)) {
                return true;
            }

            Thread.sleep(25);
        }

        return false;
    }
}
