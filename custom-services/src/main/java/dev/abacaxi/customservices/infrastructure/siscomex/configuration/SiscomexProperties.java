package dev.abacaxi.customservices.infrastructure.siscomex.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siscomex")
public record SiscomexProperties(
        String baseUrl,
        String roleType,
        String clientId,
        String clientSecret
) {
}
