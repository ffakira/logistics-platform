package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Application operation for deleting an item from a DUIMP draft.
 */
public interface DeleteDuimpItemUseCase {

    String delete(
            String declarationNumber,
            String version,
            String itemNumber
    );
}
