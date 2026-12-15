package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for updating previously saved DUIMP items.
 */
public interface UpdateDuimpItemsUseCase {

    /**
     * Updates item data for a DUIMP draft.
     *
     * @param declarationNumber DUIMP number
     * @param version DUIMP version
     * @param requestBody JSON representation of the items
     * @return response returned by Siscomex
     */
    String update(String declarationNumber, String version, String requestBody);
}
