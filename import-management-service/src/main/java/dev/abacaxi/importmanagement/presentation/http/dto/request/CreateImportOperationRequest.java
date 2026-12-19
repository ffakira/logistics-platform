package dev.abacaxi.importmanagement.presentation.http.dto.request;

import dev.abacaxi.importmanagement.domain.model.ImportMode;
import jakarta.validation.constraints.NotNull;

public record CreateImportOperationRequest(
        @NotNull ImportMode mode,
        String declarationNumber
) {
}
