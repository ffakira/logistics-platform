package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.SaveDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for initially saving DUIMP items.
 */
public class SaveDuimpItemsService implements SaveDuimpItemsUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public SaveDuimpItemsService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String save(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.saveDuimpItems(
                declarationNumber,
                version,
                requestBody
        );
    }

    private void validate(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }
        if (requestBody == null || requestBody.isBlank()) {
            throw new IllegalArgumentException("DUIMP items request body is required");
        }
    }
}
