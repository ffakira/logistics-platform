package dev.abacaxi.importmanagement.application.port;

public interface DuimpDiagnosticGateway {

    String request(String number, String version, String requestBody);

    String get(String number, String version);

    String unlock(String number, String version);
}
