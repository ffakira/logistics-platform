package dev.abacaxi.customservices.infrastructure.siscomex.configuration;

import dev.abacaxi.customservices.infrastructure.siscomex.client.SiscomexAuthenticationInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class SiscomexClientConfiguration {

    @Bean
    RestClient.Builder siscomexRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    RestClient siscomexRestClient(
            RestClient.Builder builder,
            SiscomexProperties properties
    ) {
        return builder.clone()
                .baseUrl(properties.baseUrl())
                .build();
    }

    @Bean
    RestClient siscomexAuthenticatedRestClient(
            RestClient.Builder builder,
            SiscomexProperties properties,
            SiscomexAuthenticationInterceptor interceptor
    ) {
        return builder.clone()
                .baseUrl(properties.baseUrl())
                .requestInterceptor(interceptor)
                .build();
    }

}
