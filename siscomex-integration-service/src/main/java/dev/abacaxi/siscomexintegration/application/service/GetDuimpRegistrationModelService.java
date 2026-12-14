package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

public class GetDuimpRegistrationModelService implements GetDuimpRegistrationModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public GetDuimpRegistrationModelService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String getModel(String declarationNumber, String version) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        return siscomexDuimpPort.getDuimpRegistrationModel(
                declarationNumber,
                version
        );
    }
}
