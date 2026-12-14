package dev.abacaxi.siscomexintegration.infrastructure.security;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceAuthorizationTest {

    private static final String USER_CLIENT = "logistics-cli";

    private static final String IMPORT_MANAGEMENT_SERVICE_CLIENT =
            "logistics-import-management-service";

    private static final SimpleGrantedAuthority CUSTOM_SERVICES_READ =
            new SimpleGrantedAuthority("ROLE_CUSTOM_SERVICES_READ");

    private ServiceAuthorization authorization;

    @BeforeEach
    void setUp() {
        authorization = new ServiceAuthorization();
    }

    @Test
    void shouldRecogniseUserClient() {
        assertThat(authorization.isUser(authentication(USER_CLIENT)))
                .isTrue();
    }

    @Test
    void shouldRejectImportManagementAsUser() {
        assertThat(authorization.isUser(authentication(IMPORT_MANAGEMENT_SERVICE_CLIENT)))
                .isFalse();
    }

    @Test
    void shouldRejectUnknownClientAsUser() {
        assertThat(authorization.isUser(authentication("unknown-client")))
                .isFalse();
    }

    @Test
    void shouldRejectNonJwtAuthentication() {
        var authentication = UsernamePasswordAuthenticationToken
                .unauthenticated("user", "password");

        assertThat(authorization.isUser(authentication))
                .isFalse();
    }

    @Test
    void shouldAllowUserToReadCustomsDeclaration() {
        assertThat(authorization.canReadCustomsDeclaration(
                authentication(USER_CLIENT)
        )).isTrue();
    }

    @Test
    void shouldAllowImportManagementWithReadRole() {
        assertThat(authorization.canReadCustomsDeclaration(
                authentication(IMPORT_MANAGEMENT_SERVICE_CLIENT, CUSTOM_SERVICES_READ)
        )).isTrue();
    }

    @Test
    void shouldRejectImportManagementWithoutReadRole() {
        assertThat(authorization.canReadCustomsDeclaration(
                authentication(IMPORT_MANAGEMENT_SERVICE_CLIENT)
        )).isFalse();
    }

    @Test
    void shouldRejectUnknownClientEvenWithReadRole() {
        assertThat(authorization.canReadCustomsDeclaration(
                authentication("unknown-client", CUSTOM_SERVICES_READ)
        )).isFalse();
    }

    @Test
    void shouldRejectNonJwtAuthenticationWhenReading() {
        var authentication = UsernamePasswordAuthenticationToken
                .unauthenticated("user", "password");

        assertThat(authorization.canReadCustomsDeclaration(authentication))
                .isFalse();
    }

    private JwtAuthenticationToken authentication(
            String clientId,
            SimpleGrantedAuthority... authorities
    ) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .claim("azp", clientId)
                .build();

        return new JwtAuthenticationToken(jwt, List.of(authorities));
    }
}
