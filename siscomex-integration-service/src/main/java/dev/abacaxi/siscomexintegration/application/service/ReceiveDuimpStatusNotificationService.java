package dev.abacaxi.siscomexintegration.application.service;

import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.siscomexintegration.application.model.StatusNotificationResult;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationStatus;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;

public class ReceiveDuimpStatusNotificationService
        implements ReceiveDuimpStatusNotificationUseCase {

    private final CustomsDeclarationRepository repository;
    private final SiscomexDuimpStatusMapper statusMapper;

    public ReceiveDuimpStatusNotificationService(
            CustomsDeclarationRepository repository,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        this.repository = repository;
        this.statusMapper = statusMapper;
    }

    @Override
    @Transactional
    public StatusNotificationResult receive(
            String declarationNumber,
            String version,
            String siscomexStatus,
            String occurredAt
    ) {
        CustomsDeclaration declaration = repository
                .findByTypeAndDeclarationNumber(
                        DeclarationType.DUIMP,
                        declarationNumber
                )
                .orElse(null);

        if (declaration == null) {
            return StatusNotificationResult.DECLARATION_NOT_FOUND;
        }

        DeclarationStatus newStatus = statusMapper.map(siscomexStatus)
                .orElse(null);

        if (newStatus == null) {
            return StatusNotificationResult.UNKNOWN_STATUS;
        }

        DeclarationStatus previousStatus = declaration.getStatus();

        if (previousStatus == newStatus) {
            return StatusNotificationResult.UNCHANGED;
        }

        declaration.updateStatus(newStatus);
        repository.save(declaration);

        return StatusNotificationResult.UPDATED;
    }
}
