package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import dev.abacaxi.importmanagement.domain.model.ImportItemStatus;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImportItemRepository
        extends JpaRepository<ImportItemEntity, UUID> {

    List<ImportItemEntity> findAllByOperationIdOrderBySourceRowNumberAsc(
            UUID operationId
    );

    long countByOperationIdAndStatus(
            UUID operationId,
            ImportItemStatus status
    );
}
