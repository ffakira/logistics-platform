package dev.abacaxi.customservices.infrastructure.siscomex.client;

import dev.abacaxi.customservices.infrastructure.siscomex.authentication.SiscomexTokenProvider;
import dev.abacaxi.customservices.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.support.HttpRequestWrapper;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SiscomexAuthenticationInterceptor
        implements ClientHttpRequestInterceptor {

    private final SiscomexTokenProvider tokenProvider;

    public SiscomexAuthenticationInterceptor(
            SiscomexTokenProvider tokenProvider
    ) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {

        AuthenticationResponse token = tokenProvider.getToken();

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

        tokenProvider.updateFromResponse(response.getHeaders());

        return response;
    }
}
