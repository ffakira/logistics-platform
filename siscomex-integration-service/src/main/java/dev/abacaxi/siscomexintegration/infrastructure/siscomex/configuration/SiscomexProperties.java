package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "siscomex")
public record SiscomexProperties(
        @NotBlank
        String baseUrl,

        @NotBlank
        String clientId,

        @NotBlank
        String clientSecret
) {

    public SiscomexProperties {
        if (baseUrl != null && !baseUrl.isBlank()) {
            validateBaseUrl(baseUrl);
        }
    }

    private static void validateBaseUrl(String baseUrl) {
        try {
            URI uri = URI.create(baseUrl);

            if (!uri.isAbsolute()
                    || uri.getHost() == null
                    || !("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "siscomex.base-url must be an absolute HTTP or HTTPS URL",
                    exception
            );
        }
    }
}
