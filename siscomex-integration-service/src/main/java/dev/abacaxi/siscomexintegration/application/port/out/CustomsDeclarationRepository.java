package dev.abacaxi.siscomexintegration.application.port.out;

import java.util.Optional;
import java.util.UUID;

import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;

public interface CustomsDeclarationRepository {

    CustomsDeclaration save(CustomsDeclaration declaration);

    Optional<CustomsDeclaration> findById(UUID id);

    Optional<CustomsDeclaration> findByTypeAndDeclarationNumber(
            DeclarationType type,
            String declarationNumber
    );

}
