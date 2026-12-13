package dev.abacaxi.customservices.application.port.in;

public interface GetDuimpModelUseCase {

    String getModel(String declarationNumber, String version);
}
