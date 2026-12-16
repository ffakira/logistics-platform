package dev.abacaxi.siscomexintegration.infrastructure.siscomex.client;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexProperties;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

@Component
public class SiscomexAuthenticationClient {

    private static final String AUTHENTICATION_PATH =
            "/portal/api/autenticar/chave-acesso";

    private final RestClient restClient;
    private final SiscomexProperties properties;
    private final ObjectMapper objectMapper;

    public SiscomexAuthenticationClient(
            @Qualifier("siscomexRestClient")
            RestClient siscomexRestClient,
            SiscomexProperties properties,
            ObjectMapper objectMapper
    ) {
        this.restClient = siscomexRestClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public AuthenticationResponse authenticate(SiscomexRoleType roleType) {
        ResponseEntity<String> response = restClient.post()
                .uri(AUTHENTICATION_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Role-Type", roleType.name())
                .header("Client-Id", properties.clientId())
                .header("Client-Secret", properties.clientSecret())
                .retrieve()
                .toEntity(String.class);

        HttpHeaders headers = response.getHeaders();

        String token = headers.getFirst("Set-Token");

        if (token == null) {
            token = extractTokenFromBody(response.getBody());
        }

        String csrfToken = headers.getFirst("X-CSRF-Token");
        String expiration = headers.getFirst("X-CSRF-Expiration");

        if (token == null || csrfToken == null || expiration == null) {
            throw new IllegalStateException(
                    "Siscomex authentication response is missing required tokens"
            );
        }

        return new AuthenticationResponse(
                token,
                csrfToken,
                parseExpiration(expiration)
        );
    }

    private Instant parseExpiration(String expiration) {
        try {
            return Instant.ofEpochMilli(Long.parseLong(expiration));
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                "Siscomex authentication response contains an invalid token expiration",
                exception
            );
        }
    }

    private String extractTokenFromBody(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }

        try {
            JsonNode response = objectMapper.readTree(body);
            JsonNode token = response.get("token");

            return token != null && token.isTextual()
                    ? token.asText()
                    : null;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to parse Siscomex authentication response",
                    exception
            );
        }
    }

    public record AuthenticationResponse(
            String token,
            String csrfToken,
            Instant expiresAt
    ) {
    }

}
