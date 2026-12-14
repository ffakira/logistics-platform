package dev.abacaxi.siscomexintegration.domain.model;

import java.time.Instant;
import java.util.UUID;

public record CustomsDeclarationConsultation(
        UUID id,
        UUID declarationId,
        String declarationVersion,
        String responsePayload,
        Instant consultedAt
) {
}
