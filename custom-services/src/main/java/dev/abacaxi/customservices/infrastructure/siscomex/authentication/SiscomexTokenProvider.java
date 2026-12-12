package dev.abacaxi.customservices.infrastructure.siscomex.authentication;

import java.time.Instant;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import dev.abacaxi.customservices.infrastructure.siscomex.client.SiscomexAuthenticationClient;

@Component
public class SiscomexTokenProvider {

    private static final long EXPIRATION_SAFETY_MARGIN_SECONDS = 30;

    private final SiscomexAuthenticationClient authenticationClient;

    private volatile SiscomexAuthenticationClient.AuthenticationResponse currentToken;

    public SiscomexTokenProvider(
            SiscomexAuthenticationClient authenticationClient
    ) {
        this.authenticationClient = authenticationClient;
    }

    public SiscomexAuthenticationClient.AuthenticationResponse getToken() {
        if (isTokenValid(currentToken)) {
            return currentToken;
        }

        synchronized (this) {
            if (isTokenValid(currentToken)) {
                return currentToken;
            }

            currentToken = authenticationClient.authenticate();

            return currentToken;
        }
    }

    public synchronized void updateFromResponse(HttpHeaders headers) {
        if (currentToken == null) {
            return;
        }

        String csrfToken = headers.getFirst("X-CSRF-Token");
        String expiration = headers.getFirst("X-CSRF-Expiration");

        if (csrfToken == null || expiration == null) {
            return;
        }

        currentToken = new SiscomexAuthenticationClient.AuthenticationResponse(
                currentToken.token(),
                csrfToken,
                Instant.ofEpochMilli(Long.parseLong(expiration))
        );
    }

    private boolean isTokenValid(
            SiscomexAuthenticationClient.AuthenticationResponse token
    ) {
        if (token == null) {
            return false;
        }

        Instant safeExpiration = token.expiresAt()
                .minusSeconds(EXPIRATION_SAFETY_MARGIN_SECONDS);

        return Instant.now().isBefore(safeExpiration);
    }
}
