package dev.abacaxi.siscomexintegration.application.port.in;

import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;

public interface RegisterCustomsDeclarationUseCase {

    CustomsDeclaration register(
            DeclarationType type,
            String declarationNumber
    );

}
