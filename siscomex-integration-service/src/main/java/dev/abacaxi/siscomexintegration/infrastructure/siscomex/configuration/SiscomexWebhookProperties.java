package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siscomex.webhook")
public record SiscomexWebhookProperties(
        String secret
) {
}
