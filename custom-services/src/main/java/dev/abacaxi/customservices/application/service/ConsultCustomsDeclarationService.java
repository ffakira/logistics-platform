package dev.abacaxi.customservices.application.service;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.customservices.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationConsultationRepository;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.CustomsDeclarationConsultation;
import dev.abacaxi.customservices.domain.model.DeclarationType;
import dev.abacaxi.customservices.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;

public class ConsultCustomsDeclarationService
        implements ConsultCustomsDeclarationUseCase {

    private final CustomsDeclarationRepository repository;
    private final CustomsDeclarationConsultationRepository consultationRepository;
    private final SiscomexDuimpPort siscomexDuimpPort;
    private final SiscomexDuimpStatusMapper statusMapper;

    public ConsultCustomsDeclarationService(
            CustomsDeclarationRepository repository,
            CustomsDeclarationConsultationRepository consultationRepository,
            SiscomexDuimpPort siscomexDuimpPort,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        this.repository = repository;
        this.consultationRepository = consultationRepository;
        this.siscomexDuimpPort = siscomexDuimpPort;
        this.statusMapper = statusMapper;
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

        String response = siscomexDuimpPort.findRegisteredDuimp(
                declaration.getDeclarationNumber(),
                version
        );

        statusMapper.mapResponse(response).ifPresent(newStatus -> {
            declaration.updateStatus(newStatus);
            repository.save(declaration);
        });

        consultationRepository.save(
                new CustomsDeclarationConsultation(
                        UUID.randomUUID(),
                        declarationId,
                        version,
                        response,
                        Instant.now()
                )
        );

        return response;
    }

}
