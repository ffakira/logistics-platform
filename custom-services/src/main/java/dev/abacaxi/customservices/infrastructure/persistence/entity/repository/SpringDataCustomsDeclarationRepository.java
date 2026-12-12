package dev.abacaxi.customservices.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.abacaxi.customservices.domain.model.DeclarationType;
import dev.abacaxi.customservices.infrastructure.persistence.entity.CustomsDeclarationEntity;

public interface SpringDataCustomsDeclarationRepository
        extends JpaRepository<CustomsDeclarationEntity, UUID> {

    Optional<CustomsDeclarationEntity> findByTypeAndDeclarationNumber(
            DeclarationType type,
            String declarationNumber
    );

}
