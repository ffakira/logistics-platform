package dev.abacaxi.customservices.infrastructure.siscomex.authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import dev.abacaxi.customservices.infrastructure.siscomex.client.SiscomexAuthenticationClient;
import dev.abacaxi.customservices.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;

@ExtendWith(MockitoExtension.class)
class SiscomexTokenProviderTest {

    @Mock
    private SiscomexAuthenticationClient authenticationClient;

    private SiscomexTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        tokenProvider = new SiscomexTokenProvider(authenticationClient);
    }

    @Test
    void shouldAuthenticateOnlyOnceWhileTokenIsValid() {
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate()).thenReturn(token);

        AuthenticationResponse first = tokenProvider.getToken();
        AuthenticationResponse second = tokenProvider.getToken();

        assertSame(token, first);
        assertSame(first, second);

        verify(authenticationClient, times(1)).authenticate();
    }

    @Test
    void shouldAuthenticateAgainWhenTokenIsWithinExpirationSafetyMargin() {
        AuthenticationResponse expiringToken = createToken(
                "expiring-jwt",
                "expiring-csrf",
                Instant.now().plusSeconds(10)
        );

        AuthenticationResponse refreshedToken = createToken(
                "refreshed-jwt",
                "refreshed-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate())
                .thenReturn(expiringToken, refreshedToken);

        AuthenticationResponse first = tokenProvider.getToken();
        AuthenticationResponse second = tokenProvider.getToken();

        assertSame(expiringToken, first);
        assertSame(refreshedToken, second);
        assertNotSame(first, second);

        verify(authenticationClient, times(2)).authenticate();
    }

    @Test
    void shouldUpdateCsrfTokenFromResponseHeaders() {
        AuthenticationResponse originalToken = createToken(
                "jwt-token",
                "original-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate())
                .thenReturn(originalToken);

        tokenProvider.getToken();

        Instant refreshedExpiration = Instant.now().plusSeconds(600);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-CSRF-Token", "refreshed-csrf");
        headers.set(
                "X-CSRF-Expiration",
                Long.toString(refreshedExpiration.toEpochMilli())
        );

        tokenProvider.updateFromResponse(headers);

        AuthenticationResponse updatedToken = tokenProvider.getToken();

        assertEquals("jwt-token", updatedToken.token());
        assertEquals("refreshed-csrf", updatedToken.csrfToken());
        assertEquals(
                refreshedExpiration.toEpochMilli(),
                updatedToken.expiresAt().toEpochMilli()
        );

        verify(authenticationClient, times(1)).authenticate();
    }

    @Test
    void shouldKeepExistingCsrfTokenWhenResponseDoesNotContainRenewalHeaders() {
        AuthenticationResponse originalToken = createToken(
                "jwt-token",
                "original-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate())
                .thenReturn(originalToken);

        tokenProvider.getToken();
        tokenProvider.updateFromResponse(new HttpHeaders());

        AuthenticationResponse currentToken = tokenProvider.getToken();

        assertSame(originalToken, currentToken);
        assertEquals("original-csrf", currentToken.csrfToken());

        verify(authenticationClient, times(1)).authenticate();
    }

    private AuthenticationResponse createToken(
            String token,
            String csrfToken,
            Instant expiresAt
    ) {
        return new AuthenticationResponse(
                token,
                csrfToken,
                expiresAt
        );
    }
}
