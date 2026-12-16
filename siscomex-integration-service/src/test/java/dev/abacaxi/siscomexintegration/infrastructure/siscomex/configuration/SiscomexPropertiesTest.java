package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SiscomexPropertiesTest {

    @Test
    void shouldAcceptValidHttpConfiguration() {
        assertDoesNotThrow(() ->
                new SiscomexProperties(
                        "http://localhost:8080",
                        "client-id",
                        "client-secret"
                )
        );
    }

    @Test
    void shouldAcceptValidHttpsConfiguration() {
        assertDoesNotThrow(() ->
                new SiscomexProperties(
                        "https://api.example.com",
                        "client-id",
                        "client-secret"
                )
        );
    }

    @Test
    void shouldRejectMalformedBaseUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SiscomexProperties(
                        "not-a-url",
                        "client-id",
                        "client-secret"
                )
        );
    }

    @Test
    void shouldRejectRelativeBaseUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SiscomexProperties(
                        "/api",
                        "client-id",
                        "client-secret"
                )
        );
    }

    @Test
    void shouldRejectUnsupportedBaseUrlScheme() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SiscomexProperties(
                        "ftp://api.example.com",
                        "client-id",
                        "client-secret"
                )
        );
    }
}
