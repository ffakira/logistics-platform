package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for updating DUIMP general data.
 *
 * <p>Validates the update request before delegating the operation to the
 * Siscomex integration port.</p>
 */
public class UpdateDuimpService implements UpdateDuimpUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for updating DUIMP general data.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public UpdateDuimpService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Updates the general data of a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP update request payload
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number, version,
     *         or request body is null or blank
     */
    @Override
    public String update(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.updateDuimp(
                declarationNumber,
                version,
                requestBody
        );
    }

    /**
     * Validates the required fields of the DUIMP update request.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP update request payload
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
                    "DUIMP request body is required"
            );
        }
    }
}
