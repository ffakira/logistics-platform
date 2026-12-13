package dev.abacaxi.customservices.application.port.in;

public interface GetDuimpItemsModelUseCase {
    String getModel(String declarationNumber, String version);
}
