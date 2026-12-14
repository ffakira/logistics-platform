package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.service.RecordSiscomexNotificationFailureService;

@ExtendWith(MockitoExtension.class)
class SiscomexNotificationDeadLetterConsumerTest {

    private static final String TOPIC = "customs.siscomex.notifications.DLT";

    private static final String DLT_EXCEPTION_MESSAGE =
            "kafka_dlt-exception-message";

    private static final String FALLBACK_FAILURE_REASON =
            "Original notification processing exhausted retries";

    @Mock
    private RecordSiscomexNotificationFailureService failureService;

    private SiscomexNotificationDeadLetterConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new SiscomexNotificationDeadLetterConsumer(
                JsonMapper.builder().build(),
                failureService
        );
    }

    @Test
    void shouldRecordNotificationFailureFromDeadLetterPayload() {
        UUID notificationId = UUID.randomUUID();

        ConsumerRecord<String, String> record = createRecord(
                notificationId,
                new RecordHeaders()
        );

        consumer.consume(record);

        verify(failureService).record(
                notificationId,
                FALLBACK_FAILURE_REASON
        );
    }

    @Test
    void shouldExtractFailureReasonFromKafkaHeader() {
        UUID notificationId = UUID.randomUUID();
        String failureReason = "Database connection timed out";

        RecordHeaders headers = new RecordHeaders();
        headers.add(new RecordHeader(
                DLT_EXCEPTION_MESSAGE,
                failureReason.getBytes(StandardCharsets.UTF_8)
        ));

        ConsumerRecord<String, String> record = createRecord(
                notificationId,
                headers
        );

        consumer.consume(record);

        verify(failureService).record(
                notificationId,
                failureReason
        );
    }

    @Test
    void shouldUseFallbackReasonWhenExceptionHeaderIsMissing() {
        UUID notificationId = UUID.randomUUID();

        ConsumerRecord<String, String> record = createRecord(
                notificationId,
                new RecordHeaders()
        );

        consumer.consume(record);

        verify(failureService).record(
                notificationId,
                FALLBACK_FAILURE_REASON
        );
    }

    @Test
    void shouldThrowWhenDeadLetterPayloadIsInvalid() {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                TOPIC,
                0,
                0L,
                null,
                "invalid-json"
        );

        assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(record)
        );

        verifyNoInteractions(failureService);
    }

    @Test
    void shouldThrowWhenFailureCannotBeRecorded() {
        UUID notificationId = UUID.randomUUID();

        ConsumerRecord<String, String> record = createRecord(
                notificationId,
                new RecordHeaders()
        );

        whenFailureRecordingThrows(notificationId);

        assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(record)
        );

        verify(failureService).record(
                notificationId,
                FALLBACK_FAILURE_REASON
        );
    }

    private ConsumerRecord<String, String> createRecord(
            UUID notificationId,
            RecordHeaders headers
    ) {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                TOPIC,
                0,
                0L,
                null,
                """
                {
                  "notificationId": "%s"
                }
                """.formatted(notificationId)
        );

        headers.forEach(record.headers()::add);

        return record;
    }

    private void whenFailureRecordingThrows(UUID notificationId) {
        org.mockito.Mockito.doThrow(
                new IllegalStateException("Database unavailable")
        ).when(failureService).record(
                notificationId,
                FALLBACK_FAILURE_REASON
        );
    }
}
