package dev.abacaxi.customservices.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.customservices.application.event.CustomsDeclarationStatusChanged;
import dev.abacaxi.customservices.application.model.StatusNotificationResult;
import dev.abacaxi.customservices.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationEventPublisher;
import dev.abacaxi.customservices.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.DeclarationStatus;
import dev.abacaxi.customservices.domain.model.DeclarationType;
import dev.abacaxi.customservices.infrastructure.siscomex.duimp.mapper.SiscomexDuimpStatusMapper;

public class ReceiveDuimpStatusNotificationService
        implements ReceiveDuimpStatusNotificationUseCase {

    private final CustomsDeclarationRepository repository;
    private final CustomsDeclarationEventPublisher eventPublisher;
    private final SiscomexDuimpStatusMapper statusMapper;

    public ReceiveDuimpStatusNotificationService(
            CustomsDeclarationRepository repository,
            CustomsDeclarationEventPublisher eventPublisher,
            SiscomexDuimpStatusMapper statusMapper
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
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

        eventPublisher.publish(new CustomsDeclarationStatusChanged(
                UUID.randomUUID(),
                declaration.getId(),
                declaration.getDeclarationNumber(),
                declaration.getType(),
                previousStatus,
                newStatus,
                siscomexStatus,
                version,
                occurredAt,
                Instant.now()
        ));

        return StatusNotificationResult.UPDATED;
    }

}
