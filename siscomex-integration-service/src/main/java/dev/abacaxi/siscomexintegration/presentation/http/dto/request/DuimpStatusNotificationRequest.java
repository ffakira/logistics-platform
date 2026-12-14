package dev.abacaxi.siscomexintegration.presentation.http.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DuimpStatusNotificationRequest(
        @NotNull @Valid Identificacao identificacao,
        @NotBlank String situacaoDuimp,
        @NotBlank String dataEvento
) {

    public record Identificacao(
            @NotBlank String numero,
            @NotBlank String versao
    ) {
    }

}
