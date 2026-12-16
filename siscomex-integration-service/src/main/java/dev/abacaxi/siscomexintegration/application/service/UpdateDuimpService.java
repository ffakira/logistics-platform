package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.UpdateDuimpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for updating DUIMP general data.
 */
public class UpdateDuimpService implements UpdateDuimpUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public UpdateDuimpService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String update(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.updateDuimp(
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
            throw new IllegalArgumentException(
                    "DUIMP request body is required"
            );
        }
    }
}
