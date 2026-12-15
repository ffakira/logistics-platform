package dev.abacaxi.siscomexintegration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.config.import=optional:configserver:",
        "spring.cloud.config.enabled=false",
        "spring.cloud.config.import-check.enabled=false",
        "eureka.client.enabled=false",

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
        "siscomex.client-id=test-client",
        "siscomex.client-secret=test-secret",
        "siscomex.webhook.secret=test-secret"
})
class SiscomexIntegrationApplicationTests {

    @Test
    void contextLoads() {
    }
}
