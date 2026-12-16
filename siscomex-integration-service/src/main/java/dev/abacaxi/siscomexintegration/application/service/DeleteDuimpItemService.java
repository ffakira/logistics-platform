package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.DeleteDuimpItemUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for deleting a DUIMP draft item.
 */
public class DeleteDuimpItemService implements DeleteDuimpItemUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public DeleteDuimpItemService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String delete(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        validate(declarationNumber, version, itemNumber);

        return siscomexDuimpPort.deleteDuimpItem(
                declarationNumber,
                version,
                itemNumber
        );
    }

    private void validate(
            String declarationNumber,
            String version,
            String itemNumber
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        if (itemNumber == null || itemNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP item number is required");
        }
    }
}
