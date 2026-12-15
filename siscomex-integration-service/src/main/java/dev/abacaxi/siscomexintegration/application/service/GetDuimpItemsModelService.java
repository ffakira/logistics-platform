package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

public class GetDuimpItemsModelService implements GetDuimpItemsModelUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public GetDuimpItemsModelService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String getModel(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        if (initialItem < 1) {
            throw new IllegalArgumentException(
                    "initialItem must be greater than or equal to 1"
            );
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "pageSize must be between 1 and 100"
            );
        }

        return siscomexDuimpPort.getDuimpItemsModel(
                declarationNumber,
                version,
                initialItem,
                pageSize
        );
    }
}
