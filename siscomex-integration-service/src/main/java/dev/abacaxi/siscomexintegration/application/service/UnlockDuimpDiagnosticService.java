package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.UnlockDuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for unlocking DUIMP diagnostic processing.
 *
 * <p>Validates the declaration details before delegating the unlock
 * operation to the Siscomex integration port.</p>
 */
public class UnlockDuimpDiagnosticService
        implements UnlockDuimpDiagnosticUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for unlocking DUIMP diagnostic processing.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public UnlockDuimpDiagnosticService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Unlocks diagnostic processing for a DUIMP declaration.
     *
     * @param declarationNumber DUIMP declaration number
     * @param version DUIMP version
     * @return the response returned by Siscomex
     * @throws InvalidRequestException if the declaration number or version
     *         is null or blank
     */
    @Override
    public String unlock(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new InvalidRequestException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new InvalidRequestException("DUIMP version is required");
        }

        return siscomexDuimpPort.unlockDiagnostic(
                declarationNumber,
                version
        );
    }
}
