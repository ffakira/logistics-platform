package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.apache.kafka.clients.admin.NewTopic;

import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.cloud.config.enabled=false",
                "spring.cloud.config.import-check.enabled=false",
                "eureka.client.enabled=false",
                "spring.kafka.consumer.group-id=siscomex-notification-it",
                "spring.kafka.consumer.auto-offset-reset=earliest",
                "spring.kafka.consumer.enable-auto-commit=false",
                "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
                "spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
                "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "customs.events.siscomex-notifications-topic=siscomex-notifications-it",
                "customs.events.topic=customs-declaration-events-it"
        }
)
@Testcontainers
@Import(SiscomexNotificationDeadLetterKafkaIntegrationTest.KafkaTopicConfiguration.class)
class SiscomexNotificationDeadLetterKafkaIntegrationTest {

    private static final String TOPIC = "siscomex-notifications-it";

    private static final int EXPECTED_PROCESSING_ATTEMPTS = 6;

    private static final Duration DLT_TIMEOUT = Duration.ofSeconds(45);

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

    @Container
    private static final KafkaContainer KAFKA =
            new KafkaContainer("apache/kafka:4.1.1");

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SpringDataSiscomexWebhookNotificationRepository repository;

    @MockitoBean
    private ReceiveDuimpStatusNotificationUseCase receiveStatusNotification;

    @DynamicPropertySource
    static void configureInfrastructure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add(
                "spring.datasource.driver-class-name",
                POSTGRES::getDriverClassName
        );

        registry.add(
                "spring.kafka.bootstrap-servers",
                KAFKA::getBootstrapServers
        );
    }

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute(
                "TRUNCATE TABLE customs.siscomex_webhook_notifications"
        );
    }

    @Test
    void shouldMoveNotificationToDeadLetterAfterExhaustingKafkaRetries()
            throws Exception {

        UUID notificationId = UUID.randomUUID();

        insertNotification(notificationId);

        doThrow(new IllegalStateException("Simulated downstream failure"))
                .when(receiveStatusNotification)
                .receive(
                        any(UUID.class),
                        any(Instant.class),
                        anyString(),
                        anyString(),
                        anyString(),
                        anyString()
                );

        kafkaTemplate.send(
                TOPIC,
                notificationId.toString(),
                createMessage(notificationId)
        ).get(10, TimeUnit.SECONDS);

        SiscomexWebhookNotificationEntity deadLettered =
                awaitDeadLetter(notificationId);

        assertEquals(
                "RECEIVED",
                deadLettered.getStatus().name(),
                "A failed notification must not be marked as processed"
        );

        assertNotNull(
                deadLettered.getDeadLetteredAt(),
                "The DLT consumer must persist dead_lettered_at"
        );

        assertNotNull(
                deadLettered.getFailureReason(),
                "The DLT consumer must persist the failure reason"
        );

        assertTrue(
                !deadLettered.getFailureReason().isBlank(),
                "The failure reason must not be blank"
        );

        verify(receiveStatusNotification, times(EXPECTED_PROCESSING_ATTEMPTS))
                .receive(
                        any(UUID.class),
                        any(Instant.class),
                        org.mockito.ArgumentMatchers.eq("TEST-DUIMP-001"),
                        org.mockito.ArgumentMatchers.eq("0000"),
                        org.mockito.ArgumentMatchers.eq("REGISTRADA_AGUARDANDO_CANAL"),
                        org.mockito.ArgumentMatchers.eq("2026-12-13T14:00:00Z")
                );
    }

    private void insertNotification(UUID notificationId) {
        repository.saveAndFlush(
                new SiscomexWebhookNotificationEntity(
                        notificationId,
                        "dimp-situacao-import",
                        UUID.randomUUID().toString()
                                .replace("-", "")
                                .repeat(2),
                        PAYLOAD,
                        Instant.now()
                )
        );
    }

    private SiscomexWebhookNotificationEntity awaitDeadLetter(
            UUID notificationId
    ) throws InterruptedException {

        long deadline = System.nanoTime() + DLT_TIMEOUT.toNanos();

        while (System.nanoTime() < deadline) {
            SiscomexWebhookNotificationEntity notification =
                    repository.findById(notificationId).orElseThrow();

            if (notification.getDeadLetteredAt() != null) {
                return notification;
            }

            Thread.sleep(100);
        }

        throw new AssertionError(
                "Notification was not dead-lettered within "
                        + DLT_TIMEOUT
                        + ". notificationId="
                        + notificationId
        );
    }

    private String createMessage(UUID notificationId) {
        return """
                {
                  "notificationId": "%s"
                }
                """.formatted(notificationId);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class KafkaTopicConfiguration {

        @Bean
        NewTopic siscomexNotificationsTopic() {
            return TopicBuilder.name(TOPIC)
                    .partitions(1)
                    .replicas(1)
                    .build();
        }

        @Bean
        NewTopic siscomexNotificationsDeadLetterTopic() {
            return TopicBuilder.name(TOPIC + ".DLT")
                    .partitions(1)
                    .replicas(1)
                    .build();
        }
    }
}
