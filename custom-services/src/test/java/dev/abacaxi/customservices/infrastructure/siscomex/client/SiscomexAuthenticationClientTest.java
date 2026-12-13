package dev.abacaxi.customservices.infrastructure.siscomex.client;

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

import dev.abacaxi.customservices.infrastructure.siscomex.configuration.SiscomexProperties;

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
                        "IMPEXP",
                        "test-client-id",
                        "test-client-secret"
                ),
                new ObjectMapper()
        );
    }

    @Test
    void shouldAuthenticateUsingAccessKeyCredentials() {
        Instant expiration = Instant.parse("2027-01-01T00:00:00Z");

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set("Set-Token", "test-jwt-token");
        responseHeaders.set("X-CSRF-Token", "test-csrf-token");
        responseHeaders.set(
                "X-CSRF-Expiration",
                Long.toString(expiration.toEpochMilli())
        );

        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Role-Type", "IMPEXP"))
                .andExpect(header("Client-Id", "test-client-id"))
                .andExpect(header("Client-Secret", "test-client-secret"))
                .andRespond(withSuccess().headers(responseHeaders));

        var response = client.authenticate();

        assertEquals("test-jwt-token", response.token());
        assertEquals("test-csrf-token", response.csrfToken());
        assertEquals(expiration, response.expiresAt());

        server.verify();
    }

    @Test
    void shouldFailWhenAuthenticationResponseIsMissingRequiredHeaders() {
        server.expect(requestTo(AUTHENTICATION_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                client::authenticate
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
                .andRespond(withSuccess().headers(responseHeaders));

        assertThrows(
                NumberFormatException.class,
                client::authenticate
        );

        server.verify();
    }
}
