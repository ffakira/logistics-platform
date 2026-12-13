package dev.abacaxi.customservices.infrastructure.siscomex.client;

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
}
