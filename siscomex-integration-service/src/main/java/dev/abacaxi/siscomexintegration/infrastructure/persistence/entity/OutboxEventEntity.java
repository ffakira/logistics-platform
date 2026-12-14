package dev.abacaxi.siscomexintegration.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox_events", schema = "customs")
public class OutboxEventEntity {

    @Id
    private UUID id;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(nullable = false, length = 200)
    private String topic;

    @Column(name = "message_key", nullable = false, length = 200)
    private String messageKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "claim_id")
    private UUID claimId;

    @Column(name = "claimed_until")
    private Instant claimedUntil;

    protected OutboxEventEntity() {
    }

    public OutboxEventEntity(
            UUID id,
            UUID aggregateId,
            String topic,
            String messageKey,
            String payload,
            Instant createdAt
    ) {
        this.id = id;
        this.aggregateId = aggregateId;
        this.topic = topic;
        this.messageKey = messageKey;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public String getPayload() {
        return payload;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public Instant getClaimedUntil() {
        return claimedUntil;
    }

    public void claim(UUID claimId, Instant claimedUntil) {
        this.claimId = Objects.requireNonNull(claimId);
        this.claimedUntil = Objects.requireNonNull(claimedUntil);
    }

    public void markPublished() {
        this.publishedAt = Instant.now();
        clearClaim();
    }

    public void markPublished(UUID expectedClaimId) {
        assertClaimOwnership(expectedClaimId);

        this.publishedAt = Instant.now();
        clearClaim();
    }

    public void releaseClaim(UUID expectedClaimId) {
        assertClaimOwnership(expectedClaimId);
        clearClaim();
    }

    private void assertClaimOwnership(UUID expectedClaimId) {
        if (!Objects.equals(this.claimId, expectedClaimId)) {
            throw new IllegalStateException(
                    "Publisher does not own outbox event: " + id
            );
        }
    }

    private void clearClaim() {
        this.claimId = null;
        this.claimedUntil = null;
    }

}
