package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.util.UUID;

import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.event.SiscomexNotificationQueued;
import dev.abacaxi.siscomexintegration.application.model.StatusNotificationResult;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@Component
public class SiscomexNotificationConsumer {

    private final SpringDataSiscomexWebhookNotificationRepository repository;
    private final ReceiveDuimpStatusNotificationUseCase receiveStatusNotification;
    private final JsonMapper jsonMapper;

    public SiscomexNotificationConsumer(
            SpringDataSiscomexWebhookNotificationRepository repository,
            ReceiveDuimpStatusNotificationUseCase receiveStatusNotification,
            JsonMapper jsonMapper
    ) {
        this.repository = repository;
        this.receiveStatusNotification = receiveStatusNotification;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(
            topics = "${customs.events.siscomex-notifications-topic}",
            groupId = "${spring.kafka.consumer.group-id:siscomex-integration-service}"
    )
    @Transactional
    public void consume(String message) {
        try {
            SiscomexNotificationQueued queued =
                    jsonMapper.readValue(
                            message,
                            SiscomexNotificationQueued.class
                    );

            UUID notificationId = queued.notificationId();

            SiscomexWebhookNotificationEntity notification =
                    repository.findByIdForUpdate(notificationId)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Siscomex notification not found: " + notificationId
                            ));

            if (notification.getStatus() == SiscomexWebhookNotificationStatus.PROCESSED) {
                return;
            }

            process(notification);

            notification.markProcessed();
            repository.save(notification);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not process Siscomex notification",
                    exception
            );
        }
    }

    private void process(SiscomexWebhookNotificationEntity notification)
            throws Exception {

        if (!"dimp-situacao-import".equals(notification.getEventType())) {
            throw new IllegalArgumentException(
                    "Unsupported notification event: "
                            + notification.getEventType()
            );
        }

        JsonNode payload = jsonMapper.readTree(notification.getPayload());

        String declarationNumber = text(payload, "identificacao", "numero");
        String version = text(payload, "identificacao", "versao");
        String siscomexStatus = text(payload, "situacaoDuimp");
        String occurredAt = text(payload, "dataEvento");

        StatusNotificationResult result = receiveStatusNotification.receive(
                declarationNumber,
                version,
                siscomexStatus,
                occurredAt
        );

        if (result == StatusNotificationResult.DECLARATION_NOT_FOUND
                || result == StatusNotificationResult.UNKNOWN_STATUS) {
            throw new IllegalStateException(
                    "Siscomex status notification could not be applied: "
                            + result
            );
        }
    }

    private String text(JsonNode root, String... path) {
        JsonNode current = root;

        for (String segment : path) {
            current = current.path(segment);
        }

        if (current.isMissingNode() || current.isNull()) {
            throw new IllegalArgumentException(
                    "Missing required webhook field: " + String.join(".", path)
            );
        }

        String value = current.asText();

        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(
                    "Empty required webhook field: " + String.join(".", path)
            );
        }

        return value;
    }
}
