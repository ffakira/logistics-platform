package dev.abacaxi.siscomexintegration.infrastructure.siscomex.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.authentication.SiscomexTokenProvider;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

@ExtendWith(MockitoExtension.class)
class SiscomexAuthenticationInterceptorTest {

    @Mock
    private SiscomexTokenProvider tokenProvider;

    @Mock
    private ClientHttpRequestExecution execution;

    private SiscomexAuthenticationInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new SiscomexAuthenticationInterceptor(
                tokenProvider,
                SiscomexRoleType.DEPOSIT
        );
    }

    @Test
    void shouldAttachAuthenticationHeadersToRequest() throws IOException {
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token"
        );

        when(tokenProvider.getToken(SiscomexRoleType.DEPOSIT))
                .thenReturn(token);

        when(execution.execute(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        )).thenAnswer(invocation -> {
            var request = invocation.getArgument(
                    0,
                    org.springframework.http.HttpRequest.class
            );

            assertEquals(
                    "jwt-token",
                    request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION)
            );

            assertEquals(
                    "csrf-token",
                    request.getHeaders().getFirst("X-CSRF-Token")
            );

            return new MockClientHttpResponse(
                    new byte[0],
                    org.springframework.http.HttpStatus.OK
            );
        });

        MockClientHttpRequest request = new MockClientHttpRequest(
                HttpMethod.GET,
                java.net.URI.create("https://example.test/resource")
        );

        ClientHttpResponse response = interceptor.intercept(
                request,
                new byte[0],
                execution
        );

        assertEquals(
                org.springframework.http.HttpStatus.OK,
                response.getStatusCode()
        );

        verify(tokenProvider).getToken(SiscomexRoleType.DEPOSIT);
    }

    @Test
    void shouldUpdateTokenProviderForConfiguredRole() throws IOException {
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token"
        );

        when(tokenProvider.getToken(SiscomexRoleType.DEPOSIT))
                .thenReturn(token);

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set("X-CSRF-Token", "renewed-csrf");
        responseHeaders.set(
                "X-CSRF-Expiration",
                Long.toString(
                        Instant.parse("2027-01-01T00:00:00Z").toEpochMilli()
                )
        );

        MockClientHttpResponse mockResponse = new MockClientHttpResponse(
                new byte[0],
                org.springframework.http.HttpStatus.OK
        );

        mockResponse.getHeaders().putAll(responseHeaders);

        when(execution.execute(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(mockResponse);

        MockClientHttpRequest request = new MockClientHttpRequest(
                HttpMethod.GET,
                java.net.URI.create("https://example.test/resource")
        );

        ClientHttpResponse response = interceptor.intercept(
                request,
                new byte[0],
                execution
        );

        verify(tokenProvider).updateFromResponse(
                SiscomexRoleType.DEPOSIT,
                response.getHeaders()
        );
    }

    @Test
    void shouldReturnOriginalResponseWithoutReplacingIt() throws IOException {
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token"
        );

        MockClientHttpResponse mockResponse = new MockClientHttpResponse(
                new byte[0],
                org.springframework.http.HttpStatus.NO_CONTENT
        );

        when(tokenProvider.getToken(SiscomexRoleType.DEPOSIT))
                .thenReturn(token);

        when(execution.execute(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(mockResponse);

        MockClientHttpRequest request = new MockClientHttpRequest(
                HttpMethod.GET,
                java.net.URI.create("https://example.test/resource")
        );

        ClientHttpResponse response = interceptor.intercept(
                request,
                new byte[0],
                execution
        );

        assertSame(mockResponse, response);
    }

    @Test
    void shouldNotExecuteRequestWhenAuthenticationFails() {
        RuntimeException authenticationFailure =
                new IllegalStateException("Authentication failed");
    
        when(tokenProvider.getToken(SiscomexRoleType.DEPOSIT))
                .thenThrow(authenticationFailure);
    
        MockClientHttpRequest request = new MockClientHttpRequest(
                HttpMethod.GET,
                java.net.URI.create("https://example.test/resource")
        );
    
        RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> interceptor.intercept(request, new byte[0], execution)
        );
    
        assertSame(authenticationFailure, thrown);
    
        org.mockito.Mockito.verifyNoInteractions(execution);
    }
    
    @Test
    void shouldPropagateUpstreamIOException() throws IOException {
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token"
        );
    
        IOException transportFailure = new IOException("Connection interrupted");
    
        when(tokenProvider.getToken(SiscomexRoleType.DEPOSIT))
                .thenReturn(token);
    
        when(execution.execute(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        )).thenThrow(transportFailure);
    
        MockClientHttpRequest request = new MockClientHttpRequest(
                HttpMethod.GET,
                java.net.URI.create("https://example.test/resource")
        );
    
        IOException thrown = org.junit.jupiter.api.Assertions.assertThrows(
                IOException.class,
                () -> interceptor.intercept(request, new byte[0], execution)
        );
    
        assertSame(transportFailure, thrown);
    
        org.mockito.Mockito.verify(tokenProvider)
                .getToken(SiscomexRoleType.DEPOSIT);
    
        org.mockito.Mockito.verify(tokenProvider, org.mockito.Mockito.never())
                .updateFromResponse(
                        org.mockito.ArgumentMatchers.eq(SiscomexRoleType.DEPOSIT),
                        org.mockito.ArgumentMatchers.any()
                );
    }

    private AuthenticationResponse createToken(
            String token,
            String csrfToken
    ) {
        return new AuthenticationResponse(
                token,
                csrfToken,
                Instant.now().plusSeconds(300)
        );
    }
}
