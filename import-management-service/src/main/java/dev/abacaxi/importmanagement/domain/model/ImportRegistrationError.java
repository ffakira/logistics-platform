package dev.abacaxi.importmanagement.domain.model;

/**
 * Describes a failure returned while registering an imported item.
 *
 * @param code stable error code suitable for application-level handling
 * @param message human-readable explanation of the registration failure
 */
public record ImportRegistrationError(
        String code,
        String message
) {
    public ImportRegistrationError {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Registration error code is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Registration error message is required");
        }
    }
}
