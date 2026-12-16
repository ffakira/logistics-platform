package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.DuimpQueryUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/** Application service for read-only DUIMP queries. */
public class DuimpQueryService implements DuimpQueryUseCase {
    private final SiscomexDuimpPort port;

    public DuimpQueryService(SiscomexDuimpPort port) {
        this.port = port;
    }

    @Override
    public String findRegisteredDuimp(String number, String version) {
        validate(number, version);
        return port.findRegisteredDuimp(number, version);
    }

    @Override
    public String getCalculatedValues(String number, String version) {
        validate(number, version);
        return port.getCalculatedValues(number, version);
    }

    @Override
    public String getItems(String number, String version, int initialItem, int pageSize) {
        validate(number, version);

        if (initialItem < 1) {
            throw new IllegalArgumentException("Initial item must be greater than zero");
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }

        return port.getDuimpItems(number, version, initialItem, pageSize);
    }

    @Override
    public String getItem(String number, String version, String itemNumber) {
        validate(number, version);
        requireText(itemNumber, "Item number");
        return port.getDuimpItem(number, version, itemNumber);
    }

    @Override
    public String getCalculatedItemValues(String number, String version, String itemNumber) {
        validate(number, version);
        requireText(itemNumber, "Item number");
        return port.getCalculatedItemValues(number, version, itemNumber);
    }

    private void validate(String number, String version) {
        requireText(number, "DUIMP number");
        requireText(version, "DUIMP version");
    }

    private void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
    }
}
