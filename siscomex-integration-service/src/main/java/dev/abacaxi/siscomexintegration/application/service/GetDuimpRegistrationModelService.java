package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for retrieving the DUIMP registration model.
 *
 * <p>Validates the declaration details before delegating the request to the
 * Siscomex integration port.</p>
 */
public class GetDuimpRegistrationModelService
        implements GetDuimpRegistrationModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for retrieving DUIMP registration models.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public GetDuimpRegistrationModelService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Retrieves the registration model for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @return the DUIMP registration model returned by Siscomex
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

        return siscomexDuimpPort.getDuimpRegistrationModel(
                declarationNumber,
                version
        );
    }
}
