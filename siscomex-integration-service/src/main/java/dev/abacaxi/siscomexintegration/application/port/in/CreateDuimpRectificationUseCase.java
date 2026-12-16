package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for creating a DUIMP rectification.
 */
public interface CreateDuimpRectificationUseCase {

    /**
     * Creates a rectification version of an existing DUIMP.
     *
     * @param declarationNumber DUIMP number
     * @param version current DUIMP version
     * @param requestBody JSON representation of the rectification request
     * @return response body returned by Siscomex
     */
    String create(String declarationNumber, String version, String requestBody);
}
