package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import jakarta.persistence.LockModeType;

public interface SpringDataSiscomexWebhookNotificationRepository
        extends JpaRepository<SiscomexWebhookNotificationEntity, UUID> {

    Optional<SiscomexWebhookNotificationEntity> findByEventHash(String eventHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT notification
            FROM SiscomexWebhookNotificationEntity notification
            WHERE notification.id = :id
            """)
    Optional<SiscomexWebhookNotificationEntity> findByIdForUpdate(
            @Param("id") UUID id
    );

    @Modifying
    @Query(value = """
            INSERT INTO customs.siscomex_webhook_notifications
                (id, event_type, event_hash, payload, status, received_at)
            VALUES
                (:id, :eventType, :eventHash, :payload, 'RECEIVED', :receivedAt)
            ON CONFLICT (event_hash) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID id,
            @Param("eventType") String eventType,
            @Param("eventHash") String eventHash,
            @Param("payload") String payload,
            @Param("receivedAt") Instant receivedAt
    );

    @Modifying
    @Query(value = """
            UPDATE customs.siscomex_webhook_notifications
            SET dead_lettered_at = COALESCE(dead_lettered_at, :deadLetteredAt),
                failure_reason = :failureReason
            WHERE id = :id
              AND status <> 'PROCESSED'
            """, nativeQuery = true)
    int markDeadLettered(
            @Param("id") UUID id,
            @Param("failureReason") String failureReason,
            @Param("deadLetteredAt") Instant deadLetteredAt
    );
}
