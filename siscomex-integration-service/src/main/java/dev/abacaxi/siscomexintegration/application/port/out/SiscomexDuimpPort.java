package dev.abacaxi.siscomexintegration.application.port.out;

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

    String requestDiagnostic(
            String declarationNumber,
            String version
    );

    String getDiagnostic(
            String declarationNumber,
            String version
    );

    String requestRegistration(
            String declarationNumber,
            String version,
            String requestBody
    );
}
