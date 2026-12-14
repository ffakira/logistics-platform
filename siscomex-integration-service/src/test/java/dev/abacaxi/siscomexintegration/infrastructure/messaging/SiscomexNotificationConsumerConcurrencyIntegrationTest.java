package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@DataJpaTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
        SiscomexNotificationConsumer.class,
        SiscomexNotificationConsumerConcurrencyIntegrationTest.JsonMapperConfiguration.class
})
class SiscomexNotificationConsumerConcurrencyIntegrationTest {

    private static final Duration LOCK_TIMEOUT = Duration.ofSeconds(10);

    private static final String PAYLOAD = """
            {
              "identificacao": {
                "numero": "TEST-DUIMP-001",
                "versao": "0000"
              },
              "situacaoDuimp": "REGISTRADA_AGUARDANDO_CANAL",
              "dataEvento": "2026-12-13T14:00:00Z"
            }
            """;

    @Container
    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private SiscomexNotificationConsumer consumer;

    @Autowired
    private SpringDataSiscomexWebhookNotificationRepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private ReceiveDuimpStatusNotificationUseCase receiveStatusNotification;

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
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add(
                "spring.datasource.driver-class-name",
                POSTGRES::getDriverClassName
        );
    }

    @Test
    void shouldProcessConcurrentDuplicateDeliveriesOnlyOnce()
            throws Exception {

        UUID notificationId = UUID.randomUUID();

        insertNotification(notificationId);

        CountDownLatch firstExecutionStarted = new CountDownLatch(1);
        CountDownLatch releaseFirstExecution = new CountDownLatch(1);
        CountDownLatch secondDeliveryStarted = new CountDownLatch(1);

        AtomicInteger businessOperationCount = new AtomicInteger();

        doAnswer(invocation -> {
            businessOperationCount.incrementAndGet();
            firstExecutionStarted.countDown();

            if (!releaseFirstExecution.await(
                    LOCK_TIMEOUT.toSeconds(),
                    TimeUnit.SECONDS
            )) {
                throw new IllegalStateException(
                        "Timed out waiting to release business operation"
                );
            }

            return null;

        }).when(receiveStatusNotification).receive(
                any(UUID.class),
                any(Instant.class),
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );

        String message = createMessage(notificationId);

        try (var executor = Executors.newFixedThreadPool(2)) {

            Future<?> firstDelivery = executor.submit(
                    () -> consumer.consume(message)
            );

            assertTrue(
                    firstExecutionStarted.await(
                            LOCK_TIMEOUT.toSeconds(),
                            TimeUnit.SECONDS
                    ),
                    "First delivery did not reach the business operation"
            );

            Future<?> secondDelivery = executor.submit(() -> {
                secondDeliveryStarted.countDown();
                consumer.consume(message);
            });

            try {
                assertTrue(
                        secondDeliveryStarted.await(
                                LOCK_TIMEOUT.toSeconds(),
                                TimeUnit.SECONDS
                        ),
                        "Second delivery did not start"
                );

                assertTrue(
                        awaitConsumerLockWait(LOCK_TIMEOUT),
                        "Second delivery did not block on the notification row lock"
                );

                assertEquals(
                        1,
                        businessOperationCount.get(),
                        "Only the first delivery should reach the business operation"
                );

                assertFalse(
                        secondDelivery.isDone(),
                        "Second delivery unexpectedly completed while the first held the lock"
                );

            } finally {
                releaseFirstExecution.countDown();
            }

            firstDelivery.get(
                    LOCK_TIMEOUT.toSeconds(),
                    TimeUnit.SECONDS
            );

            secondDelivery.get(
                    LOCK_TIMEOUT.toSeconds(),
                    TimeUnit.SECONDS
            );
        }

        assertEquals(
                1,
                businessOperationCount.get(),
                "The business operation must execute exactly once"
        );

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
                                UUID.randomUUID().toString()
                                        .replace("-", ""),
                                PAYLOAD,
                                Instant.now()
                        )
                )
        );
    }

    private String createMessage(UUID notificationId) {
        return """
                {
                  "notificationId": "%s"
                }
                """.formatted(notificationId);
    }

    private boolean awaitConsumerLockWait(Duration timeout)
            throws InterruptedException {

        long deadline = System.nanoTime() + timeout.toNanos();

        while (System.nanoTime() < deadline) {

            Boolean waiting = jdbcTemplate.queryForObject(
                    """
                    SELECT EXISTS (
                        SELECT 1
                        FROM pg_stat_activity
                        WHERE wait_event_type = 'Lock'
                          AND query ILIKE '%siscomex_webhook_notifications%'
                    )
                    """,
                    Boolean.class
            );

            if (Boolean.TRUE.equals(waiting)) {
                return true;
            }

            Thread.sleep(25);
        }

        return false;
    }

    @TestConfiguration
    static class JsonMapperConfiguration {

        @Bean
        JsonMapper jsonMapper() {
            return JsonMapper.builder().build();
        }
    }
}
