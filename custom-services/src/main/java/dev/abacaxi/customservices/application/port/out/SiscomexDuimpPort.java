package dev.abacaxi.customservices.application.port.out;

public interface SiscomexDuimpPort {

    String findRegisteredDuimp(
            String declarationNumber,
            String version
    );

    String getDuimpModel(
            String declarationNumber,
            String version
    );

}
