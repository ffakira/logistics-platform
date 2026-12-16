package dev.abacaxi.siscomexintegration.infrastructure.siscomex.authentication;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

@Component
public class SiscomexTokenProvider {

    private static final Logger log =
            LoggerFactory.getLogger(SiscomexTokenProvider.class);

    private static final long EXPIRATION_SAFETY_MARGIN_SECONDS = 30;

    private final SiscomexAuthenticationClient authenticationClient;

    private final ConcurrentMap<SiscomexRoleType, AuthenticationResponse> tokens =
            new ConcurrentHashMap<>();

    private final Map<SiscomexRoleType, Object> locks =
            new EnumMap<>(SiscomexRoleType.class);

    public SiscomexTokenProvider(
            SiscomexAuthenticationClient authenticationClient
    ) {
        this.authenticationClient = authenticationClient;

        for (SiscomexRoleType roleType : SiscomexRoleType.values()) {
            locks.put(roleType, new Object());
        }
    }

    public AuthenticationResponse getToken(SiscomexRoleType roleType) {
        AuthenticationResponse currentToken = tokens.get(roleType);

        if (isTokenValid(currentToken)) {
            return currentToken;
        }

        synchronized (locks.get(roleType)) {
            currentToken = tokens.get(roleType);

            if (isTokenValid(currentToken)) {
                return currentToken;
            }

            AuthenticationResponse newToken =
                    authenticationClient.authenticate(roleType);

            tokens.put(roleType, newToken);

            return newToken;
        }
    }

    public void updateFromResponse(
            SiscomexRoleType roleType,
            HttpHeaders headers
    ) {
        synchronized (locks.get(roleType)) {
            AuthenticationResponse currentToken = tokens.get(roleType);
    
            if (currentToken == null) {
                return;
            }
    
            String csrfToken = headers.getFirst("X-CSRF-Token");
            String expiration = headers.getFirst("X-CSRF-Expiration");
    
            if (csrfToken == null || csrfToken.isBlank()
                    || expiration == null || expiration.isBlank()) {
                return;
            }
    
            try {
                tokens.put(
                        roleType,
                        new AuthenticationResponse(
                                currentToken.token(),
                                csrfToken,
                                parseExpiration(expiration)
                        )
                );
            } catch (IllegalStateException exception) {
                log.warn(
                        "Ignoring invalid Siscomex token renewal metadata for role {}",
                        roleType,
                        exception
                );
            }
        }
    }

    private Instant parseExpiration(String expiration) {
        try {
            return Instant.ofEpochMilli(Long.parseLong(expiration));
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Siscomex token renewal response contains an invalid expiration",
                    exception
            );
        }
    }

    private boolean isTokenValid(AuthenticationResponse token) {
        if (token == null) {
            return false;
        }

        Instant safeExpiration = token.expiresAt()
                .minusSeconds(EXPIRATION_SAFETY_MARGIN_SECONDS);

        return Instant.now().isBefore(safeExpiration);
    }
}
