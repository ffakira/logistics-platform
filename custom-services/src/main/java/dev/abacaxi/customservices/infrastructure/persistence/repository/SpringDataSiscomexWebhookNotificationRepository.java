package dev.abacaxi.customservices.infrastructure.persistence.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.abacaxi.customservices.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;

public interface SpringDataSiscomexWebhookNotificationRepository
        extends JpaRepository<SiscomexWebhookNotificationEntity, UUID> {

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
}
