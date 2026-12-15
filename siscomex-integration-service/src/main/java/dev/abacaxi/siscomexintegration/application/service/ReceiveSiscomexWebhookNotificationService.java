package dev.abacaxi.siscomexintegration.application.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;

public class ReceiveSiscomexWebhookNotificationService
        implements ReceiveSiscomexWebhookNotificationUseCase {

    private final PersistSiscomexWebhookNotificationService persistenceService;
    private final ProcessSiscomexWebhookNotificationService processingService;
    private final RecordSiscomexNotificationFailureService failureService;

    public ReceiveSiscomexWebhookNotificationService(
            PersistSiscomexWebhookNotificationService persistenceService,
            ProcessSiscomexWebhookNotificationService processingService,
            RecordSiscomexNotificationFailureService failureService
    ) {
        this.persistenceService = persistenceService;
        this.processingService = processingService;
        this.failureService = failureService;
    }

    @Override
    public boolean receive(String eventType, String payload) {
        String eventHash = sha256(eventType + "\n" + payload);

        UUID notificationId = persistenceService.persist(
                eventType,
                eventHash,
                payload
        );

        try {
            return processingService.process(notificationId);
        } catch (RuntimeException exception) {
            try {
                failureService.record(
                        notificationId,
                        failureReason(exception)
                );
            } catch (RuntimeException recordingException) {
                exception.addSuppressed(recordingException);
            }

            throw exception;
        }
    }

    private String failureReason(RuntimeException exception) {
        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }

        return exception.getClass().getSimpleName() + ": " + message;
    }

    private String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }
}
