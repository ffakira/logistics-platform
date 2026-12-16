package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for deleting a DUIMP draft.
 */
public interface DeleteDuimpUseCase {

    /**
     * Deletes a DUIMP draft from Siscomex.
     *
     * @param declarationNumber DUIMP number
     * @param version DUIMP version
     * @return response body returned by Siscomex
     */
    String delete(String declarationNumber, String version);
}
