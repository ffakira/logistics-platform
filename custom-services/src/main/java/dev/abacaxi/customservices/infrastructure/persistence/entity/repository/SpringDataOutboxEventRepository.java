package dev.abacaxi.customservices.infrastructure.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.customservices.infrastructure.persistence.entity.OutboxEventEntity;

public interface SpringDataOutboxEventRepository
        extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();

}
