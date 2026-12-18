package dev.abacaxi.importmanagement.application.service;

import org.springframework.stereotype.Service;

import dev.abacaxi.importmanagement.application.port.DuimpDiagnosticGateway;

@Service
public class DuimpDiagnosticService {

    private final DuimpDiagnosticGateway gateway;

    public DuimpDiagnosticService(DuimpDiagnosticGateway gateway) {
        this.gateway = gateway;
    }

    public String request(String number, String version, String requestBody) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");
        requireValue(requestBody, "Diagnostic request body");

        return gateway.request(number, version, requestBody);
    }

    public String get(String number, String version) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");

        return gateway.get(number, version);
    }

    public String unlock(String number, String version) {
        requireValue(number, "DUIMP number");
        requireValue(version, "DUIMP version");

        return gateway.unlock(number, version);
    }

    private void requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
