package dev.abacaxi.customservices.application.port.out;

import dev.abacaxi.customservices.domain.model.CustomsDeclaration;

public interface CustomsDeclarationRepository {

    CustomsDeclaration save(CustomsDeclaration declaration);

}
