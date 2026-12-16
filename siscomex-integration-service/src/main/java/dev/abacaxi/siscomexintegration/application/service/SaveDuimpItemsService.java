package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for initially saving DUIMP items.
 *
 * <p>Validates the request before delegating the operation to the
 * Siscomex integration port.</p>
 */
public class SaveDuimpItemsService implements SaveDuimpItemsUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for initially saving DUIMP items.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public SaveDuimpItemsService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Saves the initial set of items for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP items request payload
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number, version,
     *         or request body is null or blank
     */
    @Override
    public String save(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.saveDuimpItems(
                declarationNumber,
                version,
                requestBody
        );
    }

    /**
     * Validates the required fields of the DUIMP items request.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param requestBody DUIMP items request payload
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
                    "DUIMP items request body is required"
            );
        }
    }
}
