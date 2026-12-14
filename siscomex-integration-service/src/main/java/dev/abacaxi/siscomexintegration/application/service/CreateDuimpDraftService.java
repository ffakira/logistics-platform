package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for creating DUIMP drafts through Siscomex.
 *
 * <p>Request validation is limited to ensuring that a JSON payload is
 * supplied. Regulatory and business validation remains the responsibility
 * of Siscomex.
 */
public class CreateDuimpDraftService implements CreateDuimpDraftUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    public CreateDuimpDraftService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Delegates DUIMP draft creation to the Siscomex outbound port.
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return the response body returned by Siscomex
     * @throws IllegalArgumentException if the request body is null or blank
     */
    @Override
    public String create(String requestBody) {
        if (requestBody == null || requestBody.isBlank()) {
            throw new IllegalArgumentException("DUIMP request body is required");
        }

        return siscomexDuimpPort.createDuimpDraft(requestBody);
    }
}
