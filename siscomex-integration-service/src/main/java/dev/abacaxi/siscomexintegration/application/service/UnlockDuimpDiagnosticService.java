package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.UnlockDuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for unlocking DUIMP diagnostic processing.
 */
public class UnlockDuimpDiagnosticService
        implements UnlockDuimpDiagnosticUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public UnlockDuimpDiagnosticService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String unlock(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        return siscomexDuimpPort.unlockDiagnostic(
                declarationNumber,
                version
        );
    }
}
