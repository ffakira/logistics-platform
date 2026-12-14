package dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.authentication.SiscomexTokenProvider;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationInterceptor;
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
            SiscomexTokenProvider tokenProvider
    ) {
        SiscomexAuthenticationInterceptor interceptor =
                new SiscomexAuthenticationInterceptor(
                        tokenProvider,
                        SiscomexRoleType.IMPEXP
                );

        return builder.clone()
                .baseUrl(properties.baseUrl())
                .requestInterceptor(interceptor)
                .build();
    }

    @Bean
    RestClient siscomexDepositAuthenticatedRestClient(
            RestClient.Builder builder,
            SiscomexProperties properties,
            SiscomexTokenProvider tokenProvider
    ) {
        SiscomexAuthenticationInterceptor interceptor =
                new SiscomexAuthenticationInterceptor(
                        tokenProvider,
                        SiscomexRoleType.DEPOSIT
                );

        return builder.clone()
                .baseUrl(properties.baseUrl())
                .requestInterceptor(interceptor)
                .build();
    }
}
