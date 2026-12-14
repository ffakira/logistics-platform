package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@Service
public class RecordSiscomexNotificationFailureService {

    private final SpringDataSiscomexWebhookNotificationRepository repository;

    public RecordSiscomexNotificationFailureService(
            SpringDataSiscomexWebhookNotificationRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
    public void record(UUID notificationId, String failureReason) {
        int updated = repository.markDeadLettered(
                notificationId,
                failureReason,
                Instant.now()
        );

        if (updated == 0) {
            throw new IllegalStateException(
                    "Could not mark notification as dead-lettered: "
                            + notificationId
            );
        }
    }
}
