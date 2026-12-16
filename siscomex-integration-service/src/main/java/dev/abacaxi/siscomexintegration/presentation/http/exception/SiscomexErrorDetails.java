package dev.abacaxi.siscomexintegration.presentation.http.exception;

import java.util.List;

/**
 * Structured validation information returned by the Siscomex API.
 *
 * @param message the top-level Siscomex message
 * @param errors individual validation errors returned by Siscomex
 * @param internalCode the optional internal Siscomex error code
 */
public record SiscomexErrorDetails(
        String message,
        List<SiscomexError> errors,
        String internalCode
) {
    public SiscomexErrorDetails {
        errors = errors == null ? List.of() : List.copyOf(errors);
    }

    /**
     * A single validation error returned in the Siscomex errors array.
     *
     * @param code the Siscomex error code, when provided
     * @param message the human-readable validation message
     */
    public record SiscomexError(String code, String message) {
    }
}
