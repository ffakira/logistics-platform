package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.RequestDuimpRegistrationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for requesting DUIMP registration.
 */
public class RequestDuimpRegistrationService
        implements RequestDuimpRegistrationUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public RequestDuimpRegistrationService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String request(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.requestRegistration(
                declarationNumber,
                version,
                requestBody
        );
    }

    private void validate(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException("DUIMP number is required");
        }

        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("DUIMP version is required");
        }

        if (requestBody == null || requestBody.isBlank()) {
            throw new IllegalArgumentException(
                    "DUIMP registration request body is required"
            );
        }
    }
}
