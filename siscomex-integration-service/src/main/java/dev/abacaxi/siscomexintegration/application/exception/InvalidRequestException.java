package dev.abacaxi.siscomexintegration.application.exception;

/**
 * Indicates that an application request contains invalid input.
 *
 * <p>This exception represents a validation failure that can be safely
 * translated into an HTTP 400 Bad Request response.</p>
 */
public class InvalidRequestException extends RuntimeException {

    /**
     * Creates an exception describing the invalid request.
     *
     * @param message description of the validation failure
     */
    public InvalidRequestException(String message) {
        super(message);
    }
}
