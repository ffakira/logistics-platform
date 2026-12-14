package dev.abacaxi.importmanagement.presentation.http.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AssociateCustomsDeclarationRequest(
        @NotNull UUID declarationId
) {
}
