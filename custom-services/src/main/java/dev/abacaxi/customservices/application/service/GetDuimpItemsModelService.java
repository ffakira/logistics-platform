package dev.abacaxi.customservices.application.service;

import dev.abacaxi.customservices.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.customservices.application.port.out.SiscomexDuimpPort;

public class GetDuimpItemsModelService implements GetDuimpItemsModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public GetDuimpItemsModelService(SiscomexDuimpPort siscomexDuimpPort) {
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

        return siscomexDuimpPort.getDuimpItemsModel(declarationNumber, version);
    }
}
