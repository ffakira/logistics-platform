package dev.abacaxi.apigateway;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.config.EnableWebFlux;

import reactor.core.publisher.Mono;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.springSecurity;

@SpringJUnitConfig(ApiGatewayApplicationTests.TestApplication.class)
class ApiGatewayApplicationTests {

    private final ApplicationContext applicationContext;

    private WebTestClient webTestClient;

    ApiGatewayApplicationTests(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient
                .bindToApplicationContext(applicationContext)
                .apply(springSecurity())
                .configureClient()
                .build();
    }

    @Test
    void webhookShouldBeAccessibleWithoutJwt() {
        webTestClient.post()
                .uri("/api/webhooks/siscomex/duimp")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("webhook");
    }

    @Test
    void shipmentEndpointShouldRejectUnauthenticatedRequests() {
        webTestClient.get()
                .uri("/api/shipments/test")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shipmentEndpointShouldAcceptAuthenticatedRequests() {
        webTestClient.get()
                .uri("/api/shipments/test")
                .headers(headers -> headers.setBearerAuth("user-token"))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void invalidJwtShouldBeRejected() {
        webTestClient.get()
                .uri("/api/shipments/test")
                .headers(headers -> headers.setBearerAuth("invalid-token"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void adminEndpointShouldRequireOperatorRole() {
        webTestClient.get()
                .uri("/api/admin/test")
                .headers(headers -> headers.setBearerAuth("user-token"))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void operatorShouldAccessAdminEndpoint() {
        webTestClient.get()
                .uri("/api/admin/test")
                .headers(headers -> headers.setBearerAuth("operator-token"))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void healthEndpointShouldBePublic() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebFlux
    @Import({
            SecurityConfiguration.class,
            TestEndpoints.class
    })
    static class TestApplication {

        @Bean
        ReactiveJwtDecoder reactiveJwtDecoder() {
            return token -> {
                List<String> roles = switch (token) {
                    case "operator-token" -> List.of("OPERATOR");
                    case "user-token" -> List.of("USER");
                    default -> null;
                };

                if (roles == null) {
                    return Mono.error(
                            new org.springframework.security.oauth2.jwt.BadJwtException(
                                    "Invalid test token"
                            )
                    );
                }

                Jwt jwt = Jwt.withTokenValue(token)
                        .header("alg", "none")
                        .claim("realm_access", Map.of("roles", roles))
                        .build();

                return Mono.just(jwt);
            };
        }
    }

    @RestController
    static class TestEndpoints {

        @PostMapping("/api/webhooks/siscomex/duimp")
        String webhook() {
            return "webhook";
        }

        @GetMapping("/api/shipments/test")
        String shipment() {
            return "shipment";
        }

        @GetMapping("/api/admin/test")
        String admin() {
            return "admin";
        }

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }
    }
}
