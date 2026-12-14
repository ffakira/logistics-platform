package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.UUID;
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
        SiscomexNotificationConsumerRetryIntegrationTest.JsonMapperConfiguration.class
})
class SiscomexNotificationConsumerRetryIntegrationTest {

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
    void shouldRollbackFailedAttemptAndProcessNotificationOnRetry() {
        UUID notificationId = UUID.randomUUID();

        insertNotification(notificationId);

        AtomicInteger invocationCount = new AtomicInteger();

        doAnswer(invocation -> {
            int attempt = invocationCount.incrementAndGet();

            if (attempt == 1) {
                throw new IllegalStateException(
                        "Simulated downstream failure"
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

        assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(message)
        );

        SiscomexWebhookNotificationEntity afterFailure =
                findNotification(notificationId);

        assertEquals(
                SiscomexWebhookNotificationStatus.RECEIVED,
                afterFailure.getStatus(),
                "Failed processing must not mark the notification as processed"
        );

        assertNull(
                afterFailure.getProcessedAt(),
                "Failed processing must roll back processed_at"
        );

        consumer.consume(message);

        SiscomexWebhookNotificationEntity afterRetry =
                findNotification(notificationId);

        assertEquals(
                2,
                invocationCount.get(),
                "The downstream operation should execute once per processing attempt"
        );

        assertEquals(
                SiscomexWebhookNotificationStatus.PROCESSED,
                afterRetry.getStatus()
        );

        assertNotNull(
                afterRetry.getProcessedAt(),
                "Successful retry must persist processed_at"
        );

        verify(receiveStatusNotification, times(2)).receive(
                any(UUID.class),
                any(Instant.class),
                eq("TEST-DUIMP-001"),
                eq("0000"),
                eq("REGISTRADA_AGUARDANDO_CANAL"),
                eq("2026-12-13T14:00:00Z")
        );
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

    private SiscomexWebhookNotificationEntity findNotification(
            UUID notificationId
    ) {
        return transactionTemplate.execute(status ->
                repository.findById(notificationId).orElseThrow()
        );
    }

    private String createMessage(UUID notificationId) {
        return """
                {
                  "notificationId": "%s"
                }
                """.formatted(notificationId);
    }

    @TestConfiguration
    static class JsonMapperConfiguration {

        @Bean
        JsonMapper jsonMapper() {
            return JsonMapper.builder().build();
        }
    }
}
