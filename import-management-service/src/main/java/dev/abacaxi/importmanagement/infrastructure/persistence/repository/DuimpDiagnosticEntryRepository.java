package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DuimpDiagnosticEntryRepository
        extends JpaRepository<DuimpDiagnosticEntryEntity, UUID> {

    List<DuimpDiagnosticEntryEntity> findAllBySnapshotId(UUID snapshotId);
}
