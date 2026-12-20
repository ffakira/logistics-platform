package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DuimpDiagnosticSnapshotRepository
        extends JpaRepository<DuimpDiagnosticSnapshotEntity, UUID> {

    List<DuimpDiagnosticSnapshotEntity> findAllByOperationIdOrderByFetchedAtDesc(
            UUID operationId
    );
}
