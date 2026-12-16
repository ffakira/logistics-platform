package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for deleting DUIMP drafts.
 *
 * <p>Validates the deletion request before delegating the operation to the
 * Siscomex integration port.</p>
 */
public class DeleteDuimpService implements DeleteDuimpUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for deleting DUIMP drafts.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public DeleteDuimpService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Deletes a DUIMP draft.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number or version
     *         is null or blank
     */
    @Override
    public String delete(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        return siscomexDuimpPort.deleteDuimp(declarationNumber, version);
    }
}
