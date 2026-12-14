package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;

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
