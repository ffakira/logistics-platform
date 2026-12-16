package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Application operation for updating DUIMP general data.
 */
public interface UpdateDuimpUseCase {

    String update(
            String declarationNumber,
            String version,
            String requestBody
    );
}
