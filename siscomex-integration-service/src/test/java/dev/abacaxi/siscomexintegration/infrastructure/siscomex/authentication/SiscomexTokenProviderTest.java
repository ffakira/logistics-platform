package dev.abacaxi.siscomexintegration.infrastructure.siscomex.authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.client.SiscomexAuthenticationClient.AuthenticationResponse;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexRoleType;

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

        when(authenticationClient.authenticate(SiscomexRoleType.IMPEXP))
                .thenReturn(token);

        AuthenticationResponse first =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        AuthenticationResponse second =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        assertSame(token, first);
        assertSame(first, second);

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.IMPEXP);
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

        when(authenticationClient.authenticate(SiscomexRoleType.IMPEXP))
                .thenReturn(expiringToken, refreshedToken);

        AuthenticationResponse first =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        AuthenticationResponse second =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        assertSame(expiringToken, first);
        assertSame(refreshedToken, second);
        assertNotSame(first, second);

        verify(authenticationClient, times(2))
                .authenticate(SiscomexRoleType.IMPEXP);
    }

    @Test
    void shouldMaintainSeparateTokensForEachRole() {
        AuthenticationResponse importExportToken = createToken(
                "impexp-jwt",
                "impexp-csrf",
                Instant.now().plusSeconds(300)
        );

        AuthenticationResponse depositToken = createToken(
                "deposit-jwt",
                "deposit-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate(SiscomexRoleType.IMPEXP))
                .thenReturn(importExportToken);

        when(authenticationClient.authenticate(SiscomexRoleType.DEPOSIT))
                .thenReturn(depositToken);

        AuthenticationResponse firstImportExport =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        AuthenticationResponse firstDeposit =
                tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        AuthenticationResponse secondImportExport =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        AuthenticationResponse secondDeposit =
                tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        assertSame(importExportToken, firstImportExport);
        assertSame(depositToken, firstDeposit);
        assertSame(importExportToken, secondImportExport);
        assertSame(depositToken, secondDeposit);

        assertNotSame(firstImportExport, firstDeposit);

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.IMPEXP);

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.DEPOSIT);
    }

    @Test
    void shouldUpdateCsrfTokenForSpecificRole() {
        AuthenticationResponse importExportToken = createToken(
                "impexp-jwt",
                "impexp-csrf",
                Instant.now().plusSeconds(300)
        );

        AuthenticationResponse depositToken = createToken(
                "deposit-jwt",
                "deposit-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate(SiscomexRoleType.IMPEXP))
                .thenReturn(importExportToken);

        when(authenticationClient.authenticate(SiscomexRoleType.DEPOSIT))
                .thenReturn(depositToken);

        tokenProvider.getToken(SiscomexRoleType.IMPEXP);
        tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        Instant refreshedExpiration = Instant.now().plusSeconds(600);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-CSRF-Token", "refreshed-csrf");
        headers.set(
                "X-CSRF-Expiration",
                Long.toString(refreshedExpiration.toEpochMilli())
        );

        tokenProvider.updateFromResponse(
                SiscomexRoleType.DEPOSIT,
                headers
        );

        AuthenticationResponse updatedDepositToken =
                tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        AuthenticationResponse unchangedImportExportToken =
                tokenProvider.getToken(SiscomexRoleType.IMPEXP);

        assertEquals("deposit-jwt", updatedDepositToken.token());
        assertEquals("refreshed-csrf", updatedDepositToken.csrfToken());
        assertEquals(
                refreshedExpiration.toEpochMilli(),
                updatedDepositToken.expiresAt().toEpochMilli()
        );

        assertSame(importExportToken, unchangedImportExportToken);
        assertEquals("impexp-csrf", unchangedImportExportToken.csrfToken());

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.IMPEXP);

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.DEPOSIT);
    }

    @Test
    void shouldKeepExistingCsrfTokenWhenResponseDoesNotContainRenewalHeaders() {
        AuthenticationResponse originalToken = createToken(
                "jwt-token",
                "original-csrf",
                Instant.now().plusSeconds(300)
        );

        when(authenticationClient.authenticate(SiscomexRoleType.DEPOSIT))
                .thenReturn(originalToken);

        tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        tokenProvider.updateFromResponse(
                SiscomexRoleType.DEPOSIT,
                new HttpHeaders()
        );

        AuthenticationResponse currentToken =
                tokenProvider.getToken(SiscomexRoleType.DEPOSIT);

        assertSame(originalToken, currentToken);
        assertEquals("original-csrf", currentToken.csrfToken());

        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.DEPOSIT);
    }

    @Test
    void shouldKeepExistingTokenWhenRenewalExpirationIsMalformed() {
        AuthenticationResponse originalToken = createToken(
                "jwt-token",
                "original-csrf",
                Instant.now().plusSeconds(300)
        );
    
        when(authenticationClient.authenticate(SiscomexRoleType.DEPOSIT))
                .thenReturn(originalToken);
    
        tokenProvider.getToken(SiscomexRoleType.DEPOSIT);
    
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-CSRF-Token", "renewed-csrf");
        headers.set("X-CSRF-Expiration", "invalid-expiration");
    
        tokenProvider.updateFromResponse(
                SiscomexRoleType.DEPOSIT,
                headers
        );
    
        AuthenticationResponse currentToken =
                tokenProvider.getToken(SiscomexRoleType.DEPOSIT);
    
        assertSame(originalToken, currentToken);
        assertEquals("original-csrf", currentToken.csrfToken());
    
        verify(authenticationClient, times(1))
                .authenticate(SiscomexRoleType.DEPOSIT);
    }

    @Test
    void shouldAuthenticateOnlyOnceWhenMultipleThreadsRequestTokenConcurrently()
            throws InterruptedException, ExecutionException {
    
        int threadCount = 10;
    
        AuthenticationResponse token = createToken(
                "jwt-token",
                "csrf-token",
                Instant.now().plusSeconds(300)
        );
    
        when(authenticationClient.authenticate(SiscomexRoleType.IMPEXP))
                .thenAnswer(invocation -> {
                    Thread.sleep(100);
                    return token;
                });
    
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    
        try {
            List<Future<AuthenticationResponse>> futures = new ArrayList<>();
    
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(
                        () -> tokenProvider.getToken(SiscomexRoleType.IMPEXP)
                ));
            }
    
            for (Future<AuthenticationResponse> future : futures) {
                assertSame(token, future.get());
            }
    
            verify(authenticationClient, times(1))
                    .authenticate(SiscomexRoleType.IMPEXP);
        } finally {
            executor.shutdownNow();
        }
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
