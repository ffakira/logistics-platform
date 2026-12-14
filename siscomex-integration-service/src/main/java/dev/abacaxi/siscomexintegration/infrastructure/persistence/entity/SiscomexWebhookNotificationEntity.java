package dev.abacaxi.siscomexintegration.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "siscomex_webhook_notifications", schema = "customs")
public class SiscomexWebhookNotificationEntity {

    @Id
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "event_hash", nullable = false, length = 64, unique = true)
    private String eventHash;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SiscomexWebhookNotificationStatus status;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "dead_lettered_at")
    private Instant deadLetteredAt;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "replay_count", nullable = false)
    private int replayCount;

    @Column(name = "last_replayed_at")
    private Instant lastReplayedAt;

    protected SiscomexWebhookNotificationEntity() {
    }

    public SiscomexWebhookNotificationEntity(
            UUID id,
            String eventType,
            String eventHash,
            String payload,
            Instant receivedAt
    ) {
        this.id = id;
        this.eventType = eventType;
        this.eventHash = eventHash;
        this.payload = payload;
        this.status = SiscomexWebhookNotificationStatus.RECEIVED;
        this.receivedAt = receivedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getEventHash() {
        return eventHash;
    }

    public String getPayload() {
        return payload;
    }

    public SiscomexWebhookNotificationStatus getStatus() {
        return status;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public Instant getDeadLetteredAt() {
        return deadLetteredAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public int getReplayCount() {
        return replayCount;
    }

    public Instant getLastReplayedAt() {
        return lastReplayedAt;
    }

    public void markProcessed() {
        this.status = SiscomexWebhookNotificationStatus.PROCESSED;
        this.processedAt = Instant.now();
        this.failureReason = null;
    }
}
