package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpRectificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for creating DUIMP rectifications.
 */
public class CreateDuimpRectificationService
        implements CreateDuimpRectificationUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public CreateDuimpRectificationService(
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    @Override
    public String create(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        validate(declarationNumber, version, requestBody);

        return siscomexDuimpPort.createRetification(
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
                    "DUIMP rectification request body is required"
            );
        }
    }
}
