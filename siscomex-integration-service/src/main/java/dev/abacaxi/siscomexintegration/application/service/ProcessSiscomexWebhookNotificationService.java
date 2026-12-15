package dev.abacaxi.siscomexintegration.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import dev.abacaxi.siscomexintegration.application.model.StatusNotificationResult;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ProcessSiscomexWebhookNotificationService {

    private static final String EXPECTED_EVENT_TYPE = "dimp-situacao-import";

    private final SpringDataSiscomexWebhookNotificationRepository repository;
    private final ReceiveDuimpStatusNotificationUseCase receiveStatusNotification;
    private final JsonMapper jsonMapper;

    public ProcessSiscomexWebhookNotificationService(
            SpringDataSiscomexWebhookNotificationRepository repository,
            ReceiveDuimpStatusNotificationUseCase receiveStatusNotification,
            JsonMapper jsonMapper
    ) {
        this.repository = repository;
        this.receiveStatusNotification = receiveStatusNotification;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public boolean process(UUID notificationId) {
        SiscomexWebhookNotificationEntity notification =
                repository.findByIdForUpdate(notificationId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Siscomex notification not found: " + notificationId
                        ));

        if (notification.getStatus()
                == SiscomexWebhookNotificationStatus.PROCESSED) {
            return false;
        }

        processNotification(notification);

        notification.markProcessed();
        repository.save(notification);

        return true;
    }

    private void processNotification(
            SiscomexWebhookNotificationEntity notification
    ) {
        if (!EXPECTED_EVENT_TYPE.equals(notification.getEventType())) {
            throw new IllegalArgumentException(
                    "Unsupported notification event: "
                            + notification.getEventType()
            );
        }

        JsonNode payload;

        try {
            payload = jsonMapper.readTree(notification.getPayload());
        } catch (JacksonException exception) {
            throw new IllegalArgumentException(
                    "Invalid Siscomex notification JSON",
                    exception
            );
        }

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
                    "Missing required webhook field: "
                            + String.join(".", path)
            );
        }

        String value = current.asString();

        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(
                    "Empty required webhook field: "
                            + String.join(".", path)
            );
        }

        return value;
    }
}
