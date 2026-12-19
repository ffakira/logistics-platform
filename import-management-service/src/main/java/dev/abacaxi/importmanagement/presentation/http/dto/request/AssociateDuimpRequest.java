package dev.abacaxi.importmanagement.presentation.http.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to associate a DUIMP with an import operation.
 *
 * @param declarationNumber DUIMP number to associate
 */
public record AssociateDuimpRequest(
        @NotBlank String declarationNumber
) {
}
