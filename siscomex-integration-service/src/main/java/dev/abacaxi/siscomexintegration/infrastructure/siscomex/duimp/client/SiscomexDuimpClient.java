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

    private static final String DUIMP_PATH =
            "/duimp-api/api/ext/duimp";

    private static final String DUIMP_VERSION_PATH =
            DUIMP_PATH + "/{numeroDuimp}/{versaoDuimp}";

    private static final String ITEMS_PATH =
            DUIMP_VERSION_PATH + "/itens";

    private static final String ITEM_PATH =
            ITEMS_PATH + "/{numeroItem}";

    private static final String DIAGNOSTICS_PATH =
            DUIMP_VERSION_PATH + "/diagnosticos";

    private static final String DIAGNOSTIC_UNLOCK_PATH =
            DIAGNOSTICS_PATH + "/desbloqueios";

    private static final String CALCULATED_VALUES_PATH =
            DUIMP_VERSION_PATH + "/valores-calculados";

    private static final String CALCULATED_ITEM_VALUES_PATH =
            ITEM_PATH + "/valores-calculados";

    private static final String MODEL_PATH =
            "/duimp-api/api/ext/modelo/duimp/{numeroDuimp}/{versaoDuimp}";

    private static final String ITEMS_MODEL_PATH =
            MODEL_PATH + "/itens";

    private static final String REGISTRATION_MODEL_PATH =
            MODEL_PATH + "/registros";

    private final RestClient restClient;

    public SiscomexDuimpClient(
            @Qualifier("siscomexAuthenticatedRestClient")
            RestClient restClient
    ) {
        this.restClient = restClient;
    }

    /**
     * POST /duimp
     * Save general data for a new DUIMP.
     */
    public String createDuimpDraft(String requestBody) {
        return restClient.post()
                .uri(DUIMP_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}
     * Retrieve an already registered DUIMP.
     */
    public String findRegisteredDuimp(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(DUIMP_VERSION_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * POST /duimp/{numero-duimp}/{versao-duimp}
     * Create a rectification version.
     */
    public String createRetification(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.post()
                .uri(DUIMP_VERSION_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * PUT /duimp/{numero-duimp}/{versao-duimp}
     * Update general declaration data.
     */
    public String updateDuimp(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.put()
                .uri(DUIMP_VERSION_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * DELETE /duimp/{numero-duimp}/{versao-duimp}
     * Delete a draft declaration and its items.
     */
    public String deleteDuimp(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.delete()
                .uri(DUIMP_VERSION_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}/valores-calculados
     */
    public String getCalculatedValues(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.get()
                .uri(CALCULATED_VALUES_PATH, numeroDuimp, versaoDuimp)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}/itens/{numero-item}
     */
    public String getDuimpItem(
            String numeroDuimp,
            String versaoDuimp,
            String numeroItem
    ) {
        return restClient.get()
                .uri(
                        ITEM_PATH,
                        numeroDuimp,
                        versaoDuimp,
                        numeroItem
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * DELETE /duimp/{numero-duimp}/{versao-duimp}/itens/{numero-item}
     */
    public String deleteDuimpItem(
            String numeroDuimp,
            String versaoDuimp,
            String numeroItem
    ) {
        return restClient.delete()
                .uri(
                        ITEM_PATH,
                        numeroDuimp,
                        versaoDuimp,
                        numeroItem
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}/itens
     *
     * inicial: first item to return, minimum 1.
     * tamanho: page size, maximum 100.
     */
    public String getDuimpItems(
            String numeroDuimp,
            String versaoDuimp,
            int initialItem,
            int pageSize
    ) {
        if (initialItem < 1) {
            throw new IllegalArgumentException(
                    "initialItem must be greater than or equal to 1"
            );
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "pageSize must be between 1 and 100"
            );
        }

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ITEMS_PATH)
                        .queryParam("inicial", initialItem)
                        .queryParam("tamanho", pageSize)
                        .build(numeroDuimp, versaoDuimp))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * POST /duimp/{numero-duimp}/{versao-duimp}/itens
     * Save items. The API accepts up to 100 items per request.
     */
    public String saveDuimpItems(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.post()
                .uri(ITEMS_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * PUT /duimp/{numero-duimp}/{versao-duimp}/itens
     * Update items. The API accepts up to 100 items per request.
     */
    public String updateDuimpItems(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.put()
                .uri(ITEMS_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}/itens/{numero-item}/valores-calculados
     */
    public String getCalculatedItemValues(
            String numeroDuimp,
            String versaoDuimp,
            String numeroItem
    ) {
        return restClient.get()
                .uri(
                        CALCULATED_ITEM_VALUES_PATH,
                        numeroDuimp,
                        versaoDuimp,
                        numeroItem
                )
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
            String versaoDuimp,
            int initialItem,
            int pageSize
    ) {
        if (initialItem < 1) {
                throw new IllegalArgumentException(
                        "initialItem must be greater than or equal to 1"
                );
        }

        if (pageSize < 1 || pageSize > 100) {
                throw new IllegalArgumentException(
                        "pageSize must be between 1 and 100"
                );
        }

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ITEMS_MODEL_PATH)
                        .queryParam("inicial", initialItem)
                        .queryParam("tamanho", pageSize)
                        .build(numeroDuimp, versaoDuimp))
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

    /**
     * POST /duimp/{numero-duimp}/{versao-duimp}/diagnosticos
     *
     * The diagnostic request body is required by the API specification.
     * The result is delivered asynchronously through a webhook.
     */
    public String requestDiagnostic(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.post()
                .uri(DIAGNOSTICS_PATH, numeroDuimp, versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }

    /**
     * GET /duimp/{numero-duimp}/{versao-duimp}/diagnosticos
     */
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

    /**
     * POST /duimp/{numero-duimp}/{versao-duimp}/diagnosticos/desbloqueios
     */
    public String unlockDiagnostic(
            String numeroDuimp,
            String versaoDuimp
    ) {
        return restClient.post()
                .uri(
                        DIAGNOSTIC_UNLOCK_PATH,
                        numeroDuimp,
                        versaoDuimp
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * Registration endpoint.
     *
     * This operation must be wired to the exact registration path and
     * request schema from the current OpenAPI specification before use.
     */
    public String requestRegistration(
            String numeroDuimp,
            String versaoDuimp,
            String requestBody
    ) {
        return restClient.post()
                .uri(DUIMP_VERSION_PATH + "/registros",
                        numeroDuimp,
                        versaoDuimp)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
    }
}
