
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
 * <p>DUIMP API base path: {@code /duimp-api/api/ext}.
 * <p>E-Docex API base path: {@code /edocex/api/ext}.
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

    private static final String EDOCEX_DOCUMENT_TYPES_BY_OPERATION_PATH =
            "/edocex/api/ext/tipos-documentos-operacao/{tipoOperacao}";

    private static final String EDOCEX_DOCUMENT_TYPE_KEYWORDS_PATH =
            "/edocex/api/ext/tipos-documentos/{idTipoDocumento}/palavras-chave";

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
     *
     * @param requestBody JSON representation of the DUIMP cover
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return JSON representation of the registered DUIMP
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp current DUIMP version
     * @param requestBody JSON representation of the rectification request
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param requestBody updated DUIMP general data
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return response body from Siscomex, if provided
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return calculated declaration values in JSON format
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param numeroItem item number
     * @return JSON representation of the requested item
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param numeroItem item number
     * @return response body from Siscomex, if provided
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
     * <p>Supports pagination through the initial item number and page size.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param initialItem first item to return, minimum 1
     * @param pageSize page size, maximum 100
     * @return paginated DUIMP items in JSON format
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param requestBody JSON representation of the items
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param requestBody JSON representation of the items
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param numeroItem item number
     * @return calculated item values in JSON format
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

    /**
     * Retrieves the DUIMP model.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return DUIMP model in JSON format
     */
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

    /**
     * Retrieves the item model for a DUIMP.
     *
     * <p>Supports pagination through the initial item number and page size.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param initialItem first item to return, minimum 1
     * @param pageSize page size, maximum 100
     * @return paginated DUIMP item model in JSON format
     */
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

    /**
     * Retrieves the registration model for a DUIMP.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return registration model in JSON format
     */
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
     * <p>The diagnostic request body is required by the API specification.
     * The result is delivered asynchronously through a webhook.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param requestBody diagnostic request JSON
     * @return JSON response from Siscomex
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return diagnostic information in JSON format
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
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @return JSON response from Siscomex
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
     * POST /duimp/{numero-duimp}/{versao-duimp}/registros
     *
     * <p>Submits a DUIMP registration request using the {@code RegistroCover}
     * payload defined by the Siscomex OpenAPI specification.
     *
     * <p>Siscomex responds with HTTP 201 Created when the request is accepted
     * for processing. Processing progress is delivered asynchronously through
     * push notifications.
     *
     * @param numeroDuimp DUIMP number
     * @param versaoDuimp DUIMP version
     * @param requestBody registration request JSON
     * @return JSON response from Siscomex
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

    /**
     * Retrieves document types available for a specific operation.
     *
     * <p>Corresponds to the Siscomex E-Docex operation:
     * {@code GET /edocex/api/ext/tipos-documentos-operacao/{tipoOperacao}}.
     *
     * <p>Uses the authenticated Siscomex IMPEXP client.
     *
     * @param operationType operation type supported by E-Docex (e.g. DUIMP)
     * @return JSON representation of the available document types
     */
    public String getDocumentTypesByOperation(String operationType) {
        return restClient.get()
                .uri(EDOCEX_DOCUMENT_TYPES_BY_OPERATION_PATH, operationType)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    /**
     * Retrieves the keywords associated with an E-Docex document type.
     *
     * <p>Corresponds to the Siscomex E-Docex operation:
     * {@code GET /edocex/api/ext/tipos-documentos/{idTipoDocumento}/palavras-chave}.
     *
     * <p>Uses the authenticated Siscomex IMPEXP client.
     *
     * @param documentTypeId identifier of the E-Docex document type
     * @return JSON representation of the document type keywords
     */
    public String getDocumentTypeKeywords(String documentTypeId) {
        return restClient.get()
                .uri(EDOCEX_DOCUMENT_TYPE_KEYWORDS_PATH, documentTypeId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }
}
