package dev.abacaxi.siscomexintegration.infrastructure.siscomex.client;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.support.HttpRequestWrapper;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.authentication.SiscomexTokenProvider;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

public class SiscomexAuthenticationInterceptor
        implements ClientHttpRequestInterceptor {

    private final SiscomexTokenProvider tokenProvider;
    private final SiscomexRoleType roleType;

    public SiscomexAuthenticationInterceptor(
            SiscomexTokenProvider tokenProvider,
            SiscomexRoleType roleType
    ) {
        this.tokenProvider = tokenProvider;
        this.roleType = roleType;
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {

        AuthenticationResponse token = tokenProvider.getToken(roleType);

        HttpRequest authenticatedRequest = new HttpRequestWrapper(request) {
            @Override
            public HttpHeaders getHeaders() {
                HttpHeaders headers = super.getHeaders();

                headers.set("Authorization", token.token());

                if (token.csrfToken() != null) {
                    headers.set("X-CSRF-Token", token.csrfToken());
                }

                return headers;
            }
        };

        ClientHttpResponse response =
                execution.execute(authenticatedRequest, body);

        tokenProvider.updateFromResponse(roleType, response.getHeaders());

        return response;
    }
}
