package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SiscomexDuimpClient {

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
