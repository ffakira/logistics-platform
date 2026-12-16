package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for requesting DUIMP registration.
 */
public interface RequestDuimpRegistrationUseCase {

    /**
     * Requests registration of a DUIMP in Siscomex.
     *
     * @param declarationNumber DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the registration request
     * @return response body returned by Siscomex
     */
    String request(
            String declarationNumber,
            String version,
            String requestBody
    );
}
