package dev.abacaxi.siscomexintegration.application.port.in;

public interface GetDuimpModelUseCase {

    String getModel(String declarationNumber, String version);
}
