package dev.abacaxi.importmanagement.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import dev.abacaxi.importmanagement.application.port.out.CustomsEventStore;
import jakarta.persistence.EntityManager;

@Repository
public class CustomsEventPersistenceAdapter implements CustomsEventStore {
    
    private final EntityManager entityManager;

    public CustomsEventPersistenceAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean exists(UUID eventId) {
        return !entityManager.createNativeQuery("""
            SELECT event_id
            FROM import_management.customs_events
            WHERE event_id = :eventId
        """)
        .setParameter("eventId", eventId)
        .getResultList()
        .isEmpty();
    }

    @Override
    public boolean insertIfAbsent(
        UUID eventId,
        UUID operationId,
        String eventType,
        UUID declarationId,
        String declarationNumber,
        String declarationVersion,
        String status,
        Instant occurredAt,
        String payloadJson,
        Instant receivedAt
    ) {
        int inserted = entityManager.createNativeQuery("""
            INSERT INTO import_management.customs_events (
                event_id,
                operation_id,
                event_type,
                declaration_id,
                declaration_number,
                declaration_version,
                declaration_status,
                occurred_at,
                payload,
                received_at
            )
            VALUES (
                :eventId,
                :operationId,
                :eventType,
                :declarationId,
                :declarationNumber,
                :declarationVersion,
                :status,
                :occurredAt,
                CAST(:payloadJson AS JSONB),
                :receivedAt
            )
            ON CONFLICT (event_id) DO NOTHING
        """)
        .setParameter("eventId", eventId)
        .setParameter("operationId", operationId)
        .setParameter("eventType", eventType)
        .setParameter("declarationId", declarationId)
        .setParameter("declarationNumber", declarationNumber)
        .setParameter("declarationVersion", declarationVersion)
        .setParameter("status", status)
        .setParameter("occurredAt", occurredAt)
        .setParameter("payloadJson", payloadJson)
        .setParameter("receivedAt", receivedAt)
        .executeUpdate();

        return inserted == 1;
    }
}
