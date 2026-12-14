package dev.abacaxi.siscomexintegration.presentation.http.dto.request;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterCustomsDeclarationRequest(

        @NotNull
        DeclarationType type,

        @NotBlank
        @Size(max = 100)
        String declarationNumber

) {
}
