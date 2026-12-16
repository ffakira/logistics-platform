package dev.abacaxi.siscomexintegration.application.port.in;

/** Requests and retrieves DUIMP diagnostic processing information. */
public interface DuimpDiagnosticUseCase {
    String request(String number, String version, String requestBody);
    String get(String number, String version);
}
