package dev.abacaxi.customservices.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("serviceAuthorization")
public class ServiceAuthorization {

    private static final String SHIPMENT_SERVICE_CLIENT =
            "logistics-shipment-service";

    private static final SimpleGrantedAuthority CUSTOM_SERVICES_READ =
            new SimpleGrantedAuthority("ROLE_CUSTOM_SERVICES_READ");

    public boolean isUser(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return false;
        }

        return !isShipmentService(jwtAuthentication);
    }

    public boolean canReadCustomsDeclaration(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return false;
        }

        if (!isShipmentService(jwtAuthentication)) {
            return true;
        }

        return authentication.getAuthorities().contains(CUSTOM_SERVICES_READ);
    }

    private boolean isShipmentService(JwtAuthenticationToken authentication) {
        return SHIPMENT_SERVICE_CLIENT.equals(
                authentication.getToken().getClaimAsString("azp")
        );
    }
}
