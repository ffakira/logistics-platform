package dev.abacaxi.customservices.application.service;

import java.util.UUID;

import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.DeclarationType;
import dev.abacaxi.customservices.application.exception.CustomsDeclarationNotFoundException;

public class ConsultCustomsDeclarationService
        implements ConsultCustomsDeclarationUseCase {

    private final CustomsDeclarationRepository repository;
    private final SiscomexDuimpPort siscomexDuimpPort;

    public ConsultCustomsDeclarationService(
            CustomsDeclarationRepository repository,
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.repository = repository;
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String consult(UUID declarationId, String version) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        CustomsDeclaration declaration = repository.findById(declarationId)
                .orElseThrow(() -> new CustomsDeclarationNotFoundException(declarationId));

        if (declaration.getType() != DeclarationType.DUIMP) {
            throw new IllegalArgumentException(
                    "Only DUIMP declarations can be consulted through this endpoint"
            );
        }

        return siscomexDuimpPort.findRegisteredDuimp(
                declaration.getDeclarationNumber(),
                version
        );
    }

}
