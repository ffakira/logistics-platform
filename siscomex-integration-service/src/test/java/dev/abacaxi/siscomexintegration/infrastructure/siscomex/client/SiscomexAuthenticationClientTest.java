package dev.abacaxi.siscomexintegration.infrastructure.siscomex.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexProperties;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

class SiscomexAuthenticationClientTest {

    private static final String BASE_URL =
            "https://val.portalunico.siscomex.gov.br";

    private static final String AUTHENTICATION_URL =
            BASE_URL + "/portal/api/autenticar/chave-acesso";

    private MockRestServiceServer server;
    private SiscomexAuthenticationClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE_URL);

        server = MockRestServiceServer.bindTo(builder).build();

        client = new SiscomexAuthenticationClient(
                builder.build(),
                new SiscomexProperties(
                        BASE_URL,
                        "test-client-id",
                        "test-client-secret"
                ),
                new ObjectMapper()
        );
    }

    @Test
    void shouldAuthenticateUsingImportExportRole() {
        Instant expiration = Instant.parse("2027-01-01T00:00:00Z");

        HttpHeaders responseHeaders = createAuthenticationHeaders(expiration);

        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Role-Type", "IMPEXP"))
                .andExpect(header("Client-Id", "test-client-id"))
                .andExpect(header("Client-Secret", "test-client-secret"))
                .andRespond(withSuccess().headers(responseHeaders));

        var response = client.authenticate(SiscomexRoleType.IMPEXP);

        assertEquals("test-jwt-token", response.token());
        assertEquals("test-csrf-token", response.csrfToken());
        assertEquals(expiration, response.expiresAt());

        server.verify();
    }

    @Test
    void shouldAuthenticateUsingDepositRole() {
        Instant expiration = Instant.parse("2027-01-01T00:00:00Z");

        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Role-Type", "DEPOSIT"))
                .andExpect(header("Client-Id", "test-client-id"))
                .andExpect(header("Client-Secret", "test-client-secret"))
                .andRespond(
                        withSuccess().headers(createAuthenticationHeaders(expiration))
                );

        var response = client.authenticate(SiscomexRoleType.DEPOSIT);

        assertEquals("test-jwt-token", response.token());

        server.verify();
    }

    @Test
    void shouldFailWhenAuthenticationResponseIsMissingRequiredHeaders() {
        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Role-Type", "IMPEXP"))
                .andRespond(withSuccess());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> client.authenticate(SiscomexRoleType.IMPEXP)
        );

        assertTrue(exception.getMessage().contains(
                "missing required tokens"
        ));

        server.verify();
    }

    @Test
    void shouldFailWhenExpirationHeaderIsMalformed() {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set("Set-Token", "test-jwt-token");
        responseHeaders.set("X-CSRF-Token", "test-csrf-token");
        responseHeaders.set("X-CSRF-Expiration", "invalid");

        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(header("Role-Type", "IMPEXP"))
                .andRespond(withSuccess().headers(responseHeaders));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> client.authenticate(SiscomexRoleType.IMPEXP)
        );

        assertTrue(exception.getMessage().contains("invalid token expiration"));
        assertTrue(exception.getCause() instanceof NumberFormatException);

        server.verify();
    }

    private HttpHeaders createAuthenticationHeaders(Instant expiration) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Set-Token", "test-jwt-token");
        headers.set("X-CSRF-Token", "test-csrf-token");
        headers.set(
                "X-CSRF-Expiration",
                Long.toString(expiration.toEpochMilli())
        );

        return headers;
    }
}
