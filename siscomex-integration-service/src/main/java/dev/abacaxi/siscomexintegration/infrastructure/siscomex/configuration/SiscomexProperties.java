package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siscomex")
public record SiscomexProperties(
        String baseUrl,
        String clientId,
        String clientSecret
) {
}
