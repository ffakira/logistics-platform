package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpRectificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for creating DUIMP rectifications.
 *
 * <p>Validates the rectification request before delegating the operation
 * to the Siscomex integration port.</p>
 */
public class CreateDuimpRectificationService
        implements CreateDuimpRectificationUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for submitting DUIMP rectification requests.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public CreateDuimpRectificationService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Creates a rectification request for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP rectification request payload
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number, version,
     *         or request body is null or blank
     */
    @Override
    public String create(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.createRetification(
                declarationNumber,
                version,
                requestBody
        );
    }

    /**
     * Validates the required fields of the DUIMP rectification request.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP rectification request payload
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
                    "DUIMP rectification request body is required"
            );
        }
    }
}
