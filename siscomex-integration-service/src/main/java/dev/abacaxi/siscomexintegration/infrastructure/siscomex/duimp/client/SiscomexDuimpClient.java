package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * HTTP client for the Siscomex DUIMP API using the IMPEXP role.
 *
 * <p>Official API specification:
 * <a href="https://docs.portalunico.siscomex.gov.br/api/dimp/intervenientes-privados.json">
 * Siscomex IMPEXP Swagger JSON
 * </a>
 *
 * <p>API base path: {@code /duimp-api/api/ext}.
 *
 * <p>Authentication is supplied by the configured authenticated
 * {@link RestClient}.
 */
@Component
public class SiscomexDuimpClient {

    private static final String DRAFT_CREATION_PATH =
            "/duimp-api/api/ext/duimp";

    private static final String CONSULTATION_PATH =
            "/duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}";

    private static final String MODEL_PATH =
            "/duimp-api/api/ext/modelo/duimp/{numeroDuimp}/{versaoDuimp}";

    private static final String ITEMS_MODEL_PATH =
            "/duimp-api/api/ext/modelo/duimp/{numeroDuimp}/{versaoDuimp}/itens";

    private static final String REGISTRATION_MODEL_PATH =
            "/duimp-api/api/ext/modelo/duimp/{numeroDuimp}/{versaoDuimp}/registros";

    private static final String DIAGNOSTICS_PATH =
            "/duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/diagnosticos";

    private static final String REGISTRATION_PATH =
            "/duimp-api/api/ext/duimp/{numeroDuimp}/{versaoDuimp}/registros";

    private final RestClient restClient;

    public SiscomexDuimpClient(
            @Qualifier("siscomexAuthenticatedRestClient")
            RestClient restClient
    ) {
        this.restClient = restClient;
    }

    /**
     * Creates a DUIMP draft using the IMPEXP API.
     *
     * <p>External operation: {@code POST /duimp-api/api/ext/duimp}.
     * The request body follows the {@code DuimpCover} schema. Siscomex
     * documents HTTP 201 for successful creation.
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return the raw JSON response from Siscomex
     */
    public String createDuimpDraft(String requestBody) {
        return restClient.post()
                .uri(DRAFT_CREATION_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    public String findRegisteredDuimp(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(CONSULTATION_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String getDuimpModel(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(MODEL_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String getDuimpItemsModel(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(ITEMS_MODEL_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String getDuimpRegistrationModel(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(REGISTRATION_MODEL_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String requestDiagnostic(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.post()
                .uri(DIAGNOSTICS_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String getDiagnostic(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(DIAGNOSTICS_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public String requestRegistration(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.post()
                .uri(REGISTRATION_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }
}
