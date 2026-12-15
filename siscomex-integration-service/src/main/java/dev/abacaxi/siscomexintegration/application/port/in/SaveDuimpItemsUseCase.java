package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for initially saving DUIMP items.
 */
public interface SaveDuimpItemsUseCase {

    /**
     * Saves item data for a DUIMP draft.
     *
     * @param declarationNumber DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the items
     * @return response returned by Siscomex
     */
    String save(String declarationNumber, String version, String requestBody);
}
