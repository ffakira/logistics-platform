package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportOperationEntity;

public interface SpringDataImportOperationRepository
        extends JpaRepository<ImportOperationEntity, UUID> {
}
