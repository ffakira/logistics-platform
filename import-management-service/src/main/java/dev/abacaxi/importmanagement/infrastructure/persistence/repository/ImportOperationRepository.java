package dev.abacaxi.importmanagement.infrastructure.persistence.repository;

import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportOperationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ImportOperationRepository
        extends JpaRepository<ImportOperationEntity, UUID> {
}
