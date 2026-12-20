package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportOperationEntity;

public interface SpringDataImportOperationRepository
        extends JpaRepository<ImportOperationEntity, UUID> {

    List<ImportOperationEntity> findAllByDeclarationNumber(String declarationNumber);
}
