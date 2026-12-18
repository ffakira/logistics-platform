package dev.abacaxi.importmanagement.infrastructure.http;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import dev.abacaxi.importmanagement.application.port.CustomsDeclarationLookup;
import dev.abacaxi.importmanagement.application.port.DuimpDiagnosticGateway;
import dev.abacaxi.importmanagement.application.service.CustomsDeclarationNotFoundException;
import dev.abacaxi.importmanagement.application.service.CustomsServiceUnavailableException;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;
import static org.springframework.security.oauth2.client.web.client.RequestAttributePrincipalResolver.principal;

@Component
public class SiscomexIntegrationHttpClient
        implements CustomsDeclarationLookup, DuimpDiagnosticGateway {

    private static final String DIAGNOSTICS_PATH =
            "/api/customs-declarations/siscomex/{number}/{version}/diagnostics";

    private final RestClient restClient;

    public SiscomexIntegrationHttpClient(RestClient customServicesRestClient) {
        this.restClient = customServicesRestClient;
    }

    @Override
    public CustomsDeclarationReference findById(UUID declarationId) {
        try {
            CustomsDeclarationResponse response = restClient.get()
                    .uri("/api/customs-declarations/{id}", declarationId)
                    .attributes(clientRegistrationId("siscomex-integration-service"))
                    .attributes(principal("import-management-service"))
                    .retrieve()
                    .body(CustomsDeclarationResponse.class);

            if (response == null) {
                throw new CustomsServiceUnavailableException(
                        new IllegalStateException("Customs service returned an empty response")
                );
            }

            return new CustomsDeclarationReference(
                    response.id(),
                    response.type(),
                    response.declarationNumber()
            );

        } catch (HttpClientErrorException.NotFound exception) {
            throw new CustomsDeclarationNotFoundException(declarationId);

        } catch (RestClientException exception) {
            throw new CustomsServiceUnavailableException(exception);
        }
    }

    @Override
    public String request(String number, String version, String requestBody) {
        try {
            return restClient.post()
                    .uri(DIAGNOSTICS_PATH, number, version)
                    .attributes(clientRegistrationId("siscomex-integration-service"))
                    .attributes(principal("import-management-service"))
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

        } catch (RestClientException exception) {
            throw new CustomsServiceUnavailableException(exception);
        }
    }

    @Override
    public String get(String number, String version) {
        try {
            return restClient.get()
                    .uri(DIAGNOSTICS_PATH, number, version)
                    .attributes(clientRegistrationId("siscomex-integration-service"))
                    .attributes(principal("import-management-service"))
                    .retrieve()
                    .body(String.class);

        } catch (RestClientException exception) {
            throw new CustomsServiceUnavailableException(exception);
        }
    }

    @Override
    public String unlock(String number, String version) {
        try {
            return restClient.post()
                    .uri(DIAGNOSTICS_PATH + "/unlock", number, version)
                    .attributes(clientRegistrationId("siscomex-integration-service"))
                    .attributes(principal("import-management-service"))
                    .retrieve()
                    .body(String.class);

        } catch (RestClientException exception) {
            throw new CustomsServiceUnavailableException(exception);
        }
    }

    private record CustomsDeclarationResponse(
            UUID id,
            String type,
            String declarationNumber
    ) {
    }
}
