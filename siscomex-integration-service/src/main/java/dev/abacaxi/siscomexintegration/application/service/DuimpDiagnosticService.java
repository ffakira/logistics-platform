package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.DuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/** Application service for DUIMP diagnostic requests and queries. */
public class DuimpDiagnosticService implements DuimpDiagnosticUseCase {
    private final SiscomexDuimpPort port;

    public DuimpDiagnosticService(SiscomexDuimpPort port) {
        this.port = port;
    }

    @Override
    public String request(String number, String version, String requestBody) {
        validate(number, version);
        requireText(requestBody, "Diagnostic request body");
        return port.requestDiagnostic(number, version, requestBody);
    }

    @Override
    public String get(String number, String version) {
        validate(number, version);
        return port.getDiagnostic(number, version);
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
