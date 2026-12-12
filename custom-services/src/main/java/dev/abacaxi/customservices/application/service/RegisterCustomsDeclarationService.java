package dev.abacaxi.customservices.application.service;

import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.DeclarationType;

import java.util.Objects;

public class RegisterCustomsDeclarationService implements RegisterCustomsDeclarationUseCase {

    private final CustomsDeclarationRepository repository;

    public RegisterCustomsDeclarationService(CustomsDeclarationRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public CustomsDeclaration register(
            DeclarationType type,
            String declarationNumber
    ) {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                type,
                declarationNumber
        );

        return repository.save(declaration);
    }

}
