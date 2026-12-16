package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

class SiscomexPropertiesBindingTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(ValidationAutoConfiguration.class)
                    )
                    .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldBindValidConfiguration() {
        contextRunner
                .withPropertyValues(
                        "siscomex.base-url=https://api.example.com",
                        "siscomex.client-id=test-client",
                        "siscomex.client-secret=test-secret"
                )
                .run(context ->
                        assertThat(context).hasNotFailed()
                );
    }

    @Test
    void shouldRejectMissingClientId() {
        contextRunner
                .withPropertyValues(
                        "siscomex.base-url=https://api.example.com",
                        "siscomex.client-secret=test-secret"
                )
                .run(context ->
                        assertThat(context).hasFailed()
                );
    }

    @Test
    void shouldRejectBlankClientSecret() {
        contextRunner
                .withPropertyValues(
                        "siscomex.base-url=https://api.example.com",
                        "siscomex.client-id=test-client",
                        "siscomex.client-secret="
                )
                .run(context ->
                        assertThat(context).hasFailed()
                );
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(SiscomexProperties.class)
    static class TestConfiguration {
    }
}
