package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.adapter;

import org.springframework.stereotype.Component;

import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.client.SiscomexDuimpClient;

/**
 * Implements the Siscomex DUIMP outbound port using the HTTP client.
 *
 * <p>This adapter keeps application operations independent of the
 * external Siscomex HTTP implementation.
 */
@Component
public class SiscomexDuimpAdapter implements SiscomexDuimpPort {

    private final SiscomexDuimpClient client;

    public SiscomexDuimpAdapter(SiscomexDuimpClient client) {
        this.client = client;
    }

    @Override
    public String findRegisteredDuimp(
            String declarationNumber,
            String version
    ) {
        return client.findRegisteredDuimp(declarationNumber, version);
    }

    @Override
    public String getDuimpModel(
            String declarationNumber,
            String version
    ) {
        return client.getDuimpModel(declarationNumber, version);
    }

    @Override
    public String getDuimpItemsModel(
            String declarationNumber,
            String version
    ) {
        return client.getDuimpItemsModel(declarationNumber, version);
    }

    @Override
    public String getDuimpRegistrationModel(
            String declarationNumber,
            String version
    ) {
        return client.getDuimpRegistrationModel(declarationNumber, version);
    }

    @Override
    public String requestDiagnostic(
            String declarationNumber,
            String version
    ) {
        return client.requestDiagnostic(declarationNumber, version);
    }

    @Override
    public String getDiagnostic(
            String declarationNumber,
            String version
    ) {
        return client.getDiagnostic(declarationNumber, version);
    }

    @Override
    public String requestRegistration(
            String declarationNumber,
            String version,
            String requestBody
    ) {
        return client.requestRegistration(
                declarationNumber,
                version,
                requestBody
        );
    }

    /**
     * Delegates DUIMP draft creation to the Siscomex HTTP client.
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return the raw JSON response returned by Siscomex
     */
    @Override
    public String createDuimpDraft(String requestBody) {
        return client.createDuimpDraft(requestBody);
    }
}
