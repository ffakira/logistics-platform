package dev.abacaxi.siscomexintegration.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("serviceAuthorization")
public class ServiceAuthorization {

    private static final String USER_CLIENT = "logistics-cli";

    private static final String IMPORT_MANAGEMENT_SERVICE_CLIENT =
            "logistics-import-management-service";

    private static final SimpleGrantedAuthority CUSTOM_SERVICES_READ =
            new SimpleGrantedAuthority("ROLE_CUSTOM_SERVICES_READ");

    public boolean isUser(Authentication authentication) {
        return hasClient(authentication, USER_CLIENT);
    }

    public boolean canReadCustomsDeclaration(Authentication authentication) {
        if (hasClient(authentication, USER_CLIENT)) {
            return true;
        }

        return hasClient(authentication, IMPORT_MANAGEMENT_SERVICE_CLIENT)
                && authentication.getAuthorities().contains(CUSTOM_SERVICES_READ);
    }

    private boolean hasClient(Authentication authentication, String clientId) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return false;
        }

        return clientId.equals(
                jwtAuthentication.getToken().getClaimAsString("azp")
        );
    }
}
