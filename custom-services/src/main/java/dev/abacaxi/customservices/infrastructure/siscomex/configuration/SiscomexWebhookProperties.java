package dev.abacaxi.customservices.infrastructure.siscomex.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "siscomex.webhook")
public record SiscomexWebhookProperties(
        String secret
) {
}
