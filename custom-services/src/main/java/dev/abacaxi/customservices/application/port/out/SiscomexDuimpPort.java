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

    String getDuimpItemsModel(
            String declarationNumber,
            String version
    );

    String getDuimpRegistrationModel(
            String declarationNumber,
            String version
    );
}
