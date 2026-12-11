package dev.abacaxi.customservices.presentation.http.dto.response;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.domain.model.DeclarationStatus;
import dev.abacaxi.customservices.domain.model.DeclarationType;

public record CustomsDeclarationResponse(
        UUID id,
        DeclarationType type,
        String declarationNumber,
        DeclarationStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public static CustomsDeclarationResponse from(
            CustomsDeclaration declaration
    ) {
        return new CustomsDeclarationResponse(
                declaration.getId(),
                declaration.getType(),
                declaration.getDeclarationNumber(),
                declaration.getStatus(),
                declaration.getCreatedAt(),
                declaration.getUpdatedAt()
        );
    }

}
