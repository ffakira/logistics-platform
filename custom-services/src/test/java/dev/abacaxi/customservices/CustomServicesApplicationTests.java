package dev.abacaxi.customservices;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.config.import=optional:configserver:",
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "eureka.client.enabled=false",

        // Customs events
        "customs.events.topic=customs.declaration.status-changed",
        "customs.events.outbox-poll-interval=1000",
        "customs.events.siscomex-notifications-topic=customs.siscomex.duimp.notifications",

        // Database
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.open-in-view=false",
        "spring.jpa.properties.hibernate.default_schema=customs",

        // Flyway
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration",
        "spring.flyway.schemas=customs",
        "spring.flyway.default-schema=customs",
        "spring.flyway.create-schemas=true",

        // Siscomex test configuration
        "siscomex.base-url=https://val.portalunico.siscomex.gov.br",
        "siscomex.role-type=IMPEXP",
        "siscomex.client-id=test-client",
        "siscomex.client-secret=test-secret",
        "siscomex.webhook.secret=test-secret",

        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/logistics",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8180/realms/logistics/protocol/openid-connect/certs",
})
class CustomServicesApplicationTests {

    @Test
    void contextLoads() {
    }

}
