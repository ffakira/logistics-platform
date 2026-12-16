package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for retrieving the DUIMP model.
 *
 * <p>Validates the declaration details before delegating the request to the
 * Siscomex integration port.</p>
 */
public class GetDuimpModelService implements GetDuimpModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for retrieving DUIMP models.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public GetDuimpModelService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Retrieves the model for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @return the DUIMP model returned by Siscomex
     * @throws InvalidRequestException if the declaration number or version
     *         is null or blank
     */
    @Override
    public String getModel(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        return siscomexDuimpPort.getDuimpModel(declarationNumber, version);
    }
}
