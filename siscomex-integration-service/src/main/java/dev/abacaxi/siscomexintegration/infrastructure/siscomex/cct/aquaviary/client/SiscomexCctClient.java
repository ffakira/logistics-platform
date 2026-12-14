package dev.abacaxi.siscomexintegration.infrastructure.siscomex.cct.aquaviary.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SiscomexCctClient {

    private static final String STOCK_PATH =
            "/cct/api/ext/imp/estoque/pos-acd";

    private final RestClient restClient;

    public SiscomexCctClient(
            @Qualifier("siscomexDepositAuthenticatedRestClient")
            RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public String consultStock(List<String> numbers) {
        String query = String.join(",", numbers);

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(STOCK_PATH)
                        .queryParam("numeros", query)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }
}
