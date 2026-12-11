package dev.abacaxi.customservices.application.port.in;

import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.DeclarationType;

public interface RegisterCustomsDeclarationUseCase {

    CustomsDeclaration register(
            DeclarationType type,
            String declarationNumber
    );

}
