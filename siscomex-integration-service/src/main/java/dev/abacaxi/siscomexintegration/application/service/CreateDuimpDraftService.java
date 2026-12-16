package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpDraftUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for creating DUIMP drafts through Siscomex.
 *
 * <p>Request validation is limited to ensuring that a JSON payload is
 * supplied. Regulatory and business validation remains the responsibility
 * of Siscomex.</p>
 */
public class CreateDuimpDraftService implements CreateDuimpDraftUseCase {

    private final SiscomexDuimpPort siscomexDuimpPort;

    /**
     * Creates a service for submitting DUIMP draft creation requests.
     *
     * @param siscomexDuimpPort port used to communicate with Siscomex
     */
    public CreateDuimpDraftService(SiscomexDuimpPort siscomexDuimpPort) {
        this.siscomexDuimpPort = siscomexDuimpPort;
    }

    /**
     * Creates a DUIMP draft through Siscomex.
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return the response body returned by Siscomex
     * @throws InvalidRequestException if the request body is null or blank
     */
    @Override
    public String create(String requestBody) {
        if (requestBody == null || requestBody.isBlank()) {
            throw new InvalidRequestException(
                    "DUIMP request body is required"
            );
        }

        return siscomexDuimpPort.createDuimpDraft(requestBody);
    }
}
