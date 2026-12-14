package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.event.SiscomexNotificationQueued;
import dev.abacaxi.siscomexintegration.application.service.RecordSiscomexNotificationFailureService;

@Component
public class SiscomexNotificationDeadLetterConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(SiscomexNotificationDeadLetterConsumer.class);

    private static final String DLT_EXCEPTION_MESSAGE =
            "kafka_dlt-exception-message";

    private final JsonMapper jsonMapper;
    private final RecordSiscomexNotificationFailureService failureService;

    public SiscomexNotificationDeadLetterConsumer(
            JsonMapper jsonMapper,
            RecordSiscomexNotificationFailureService failureService
    ) {
        this.jsonMapper = jsonMapper;
        this.failureService = failureService;
    }

    @KafkaListener(
            topics = "${customs.events.siscomex-notifications-topic}.DLT",
            groupId = "${spring.kafka.consumer.group-id:siscomex-integration-service}-dlt"
    )
    public void consume(ConsumerRecord<String, String> record) {
        try {
            SiscomexNotificationQueued notification =
                    jsonMapper.readValue(
                            record.value(),
                            SiscomexNotificationQueued.class
                    );

            UUID notificationId = notification.notificationId();

            String failureReason = extractFailureReason(record);

            failureService.record(notificationId, failureReason);

            log.warn(
                    "Siscomex notification moved to DLT. notificationId={}, reason={}",
                    notificationId,
                    failureReason
            );

        } catch (Exception exception) {
            log.error(
                    "Could not process Siscomex dead-letter record. topic={}, partition={}, offset={}",
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    exception
            );

            throw new IllegalStateException(
                    "Could not record Siscomex notification failure",
                    exception
            );
        }
    }

    private String extractFailureReason(
            ConsumerRecord<String, String> record
    ) {
        Header header = record.headers().lastHeader(DLT_EXCEPTION_MESSAGE);

        if (header == null || header.value() == null) {
            return "Original notification processing exhausted retries";
        }

        return new String(header.value(), StandardCharsets.UTF_8);
    }
}
