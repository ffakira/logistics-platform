package dev.abacaxi.siscomexintegration.application.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.event.SiscomexNotificationQueued;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

public class ReceiveSiscomexWebhookNotificationService
        implements ReceiveSiscomexWebhookNotificationUseCase {

    private final SpringDataSiscomexWebhookNotificationRepository inboxRepository;
    private final SpringDataOutboxEventRepository outboxRepository;
    private final JsonMapper jsonMapper;
    private final String topic;

    public ReceiveSiscomexWebhookNotificationService(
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

    @Override
    @Transactional
    public boolean receive(String eventType, String payload) {
        String eventHash = sha256(eventType + "\n" + payload);
        UUID notificationId = UUID.randomUUID();
        Instant receivedAt = Instant.now();

        int inserted = inboxRepository.insertIfAbsent(
                notificationId,
                eventType,
                eventHash,
                payload,
                receivedAt
        );

        if (inserted == 0) {
            return false;
        }

        try {
            String eventPayload = jsonMapper.writeValueAsString(
                    new SiscomexNotificationQueued(notificationId)
            );

            outboxRepository.save(new OutboxEventEntity(
                    notificationId,
                    notificationId,
                    topic,
                    notificationId.toString(),
                    eventPayload,
                    receivedAt
            ));

            return true;
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not persist Siscomex notification outbox event",
                    exception
            );
        }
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
