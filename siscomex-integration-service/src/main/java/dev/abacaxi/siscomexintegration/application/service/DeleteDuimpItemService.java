package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for deleting an item from a DUIMP draft.
 *
 * <p>Validates the deletion request before delegating the operation to the
 * Siscomex integration port.</p>
 */
public class DeleteDuimpItemService implements DeleteDuimpItemUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for deleting DUIMP draft items.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public DeleteDuimpItemService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Deletes an item from a DUIMP draft.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param itemNumber DUIMP item number
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number, version,
     *         or item number is null or blank
     */
    @Override
    public String delete(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        validate(declarationNumber, version, itemNumber);

        return siscomexDuimpPort.deleteDuimpItem(
                declarationNumber,
                version,
                itemNumber
        );
    }

    /**
     * Validates the required fields of the DUIMP item deletion request.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @param itemNumber DUIMP item number
     * @throws InvalidRequestException if any required field is null or blank
     */
    private void validate(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        if (itemNumber == null || itemNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP item number is required");
        }
    }
}
