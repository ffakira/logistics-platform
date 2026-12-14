package dev.abacaxi.siscomexintegration.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.CustomsDeclarationEntity;

public interface SpringDataCustomsDeclarationRepository
        extends JpaRepository<CustomsDeclarationEntity, UUID> {

    Optional<CustomsDeclarationEntity> findByTypeAndDeclarationNumber(
            DeclarationType type,
            String declarationNumber
    );

}
