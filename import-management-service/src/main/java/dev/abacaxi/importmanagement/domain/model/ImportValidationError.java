package dev.abacaxi.importmanagement.domain.model;

/**
 * Describes a validation failure associated with a spreadsheet field.
 *
 * @param code stable error code suitable for application-level handling
 * @param field spreadsheet field associated with the error, if applicable
 * @param message human-readable explanation of the validation failure
 */
public record ImportValidationError(
        String code,
        String field,
        String message
) {
    public ImportValidationError {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Validation error code is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Validation error message is required");
        }
    }
}
