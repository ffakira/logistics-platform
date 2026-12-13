package dev.abacaxi.customservices.application.port.in;

public interface GetDuimpRegistrationModelUseCase {
    String getModel(String declarationNumber, String version);
}
