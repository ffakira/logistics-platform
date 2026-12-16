package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.RequestDuimpRegistrationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for requesting DUIMP registration.
 *
 * <p>Validates the registration request before delegating it to the
 * Siscomex integration port.</p>
 */
public class RequestDuimpRegistrationService
        implements RequestDuimpRegistrationUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for requesting DUIMP registration.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public RequestDuimpRegistrationService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Requests registration of a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody registration request payload
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number, version,
     *         or request body is null or blank
     */
    @Override
    public String request(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.requestRegistration(
                declarationNumber,
                version,
                requestBody
        );
    }

    /**
     * Validates the required registration request fields.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody registration request payload
     * @throws InvalidRequestException if any required field is null or blank
     */
    private void validate(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        if (requestBody == null || requestBody.isBlank()) {
            throw new InvalidRequestException(
                    "DUIMP registration request body is required"
            );
        }
    }
}
