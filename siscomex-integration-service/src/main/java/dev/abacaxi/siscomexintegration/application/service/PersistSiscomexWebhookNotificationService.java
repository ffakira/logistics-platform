package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@Service
public class PersistSiscomexWebhookNotificationService {

    private final SpringDataSiscomexWebhookNotificationRepository repository;

    public PersistSiscomexWebhookNotificationService(
            SpringDataSiscomexWebhookNotificationRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
    public UUID persist(
            String eventType,
            String eventHash,
            String payload
    ) {
        UUID notificationId = UUID.randomUUID();

        int inserted = repository.insertIfAbsent(
                notificationId,
                eventType,
                eventHash,
                payload,
                Instant.now()
        );

        if (inserted == 1) {
            return notificationId;
        }

        return repository.findByEventHash(eventHash)
                .map(notification -> notification.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Notification conflict detected, but the existing "
                                + "inbox record could not be found"
                ));
    }
}
