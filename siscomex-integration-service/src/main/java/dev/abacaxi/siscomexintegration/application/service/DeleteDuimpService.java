package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for deleting DUIMP drafts.
 */
public class DeleteDuimpService implements DeleteDuimpUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public DeleteDuimpService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String delete(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        return siscomexDuimpPort.deleteDuimp(declarationNumber, version);
    }
}
