package dev.abacaxi.siscomexintegration.application.port.in;

/**
 * Defines the application operation for unlocking DUIMP diagnostics.
 */
public interface UnlockDuimpDiagnosticUseCase {

    /**
     * Requests the unlocking of DUIMP diagnostic processing.
     *
     * @param declarationNumber DUIMP number
     * @param version DUIMP version
     * @return response body returned by Siscomex
     */
    String unlock(String declarationNumber, String version);
}
