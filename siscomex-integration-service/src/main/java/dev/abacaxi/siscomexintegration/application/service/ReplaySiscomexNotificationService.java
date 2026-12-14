package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.event.SiscomexNotificationQueued;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@Service
public class ReplaySiscomexNotificationService {

    private final SpringDataSiscomexWebhookNotificationRepository inboxRepository;
    private final SpringDataOutboxEventRepository outboxRepository;
    private final JsonMapper jsonMapper;
    private final String topic;

    public ReplaySiscomexNotificationService(
            SpringDataSiscomexWebhookNotificationRepository inboxRepository,
            SpringDataOutboxEventRepository outboxRepository,
            JsonMapper jsonMapper,
            @Value("${customs.events.siscomex-notifications-topic}")
            String topic
    ) {
        this.inboxRepository = inboxRepository;
        this.outboxRepository = outboxRepository;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @Transactional
    public void replay(UUID notificationId) {
        Instant replayedAt = Instant.now();

        int updated = inboxRepository.markReplayRequested(
                notificationId,
                replayedAt
        );

        if (updated == 0) {
            throw new IllegalStateException(
                    "Notification is not eligible for replay: " + notificationId
            );
        }

        try {
            String payload = jsonMapper.writeValueAsString(
                    new SiscomexNotificationQueued(notificationId)
            );

            outboxRepository.save(new OutboxEventEntity(
                    UUID.randomUUID(),
                    notificationId,
                    topic,
                    notificationId.toString(),
                    payload,
                    replayedAt
            ));

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not persist Siscomex notification replay event",
                    exception
            );
        }
    }
}
