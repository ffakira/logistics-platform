package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpItemsUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for updating previously saved DUIMP items.
 */
public class UpdateDuimpItemsService implements UpdateDuimpItemsUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public UpdateDuimpItemsService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String update(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.updateDuimpItems(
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
