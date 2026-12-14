package dev.abacaxi.siscomexintegration.application.event;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationStatus;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;

public record CustomsDeclarationStatusChanged(
        UUID eventId,
        UUID declarationId,
        String declarationNumber,
        DeclarationType declarationType,
        DeclarationStatus previousStatus,
        DeclarationStatus currentStatus,
        String siscomexStatus,
        String siscomexVersion,
        String occurredAt,
        Instant receivedAt
) {
}
