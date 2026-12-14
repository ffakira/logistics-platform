package dev.abacaxi.siscomexintegration.application.port.in;

public interface GetDuimpRegistrationModelUseCase {
    String getModel(String declarationNumber, String version);
}
