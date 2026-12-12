package dev.abacaxi.customservices;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.config.import=optional:configserver:http://localhost:8888",
        "eureka.client.enabled=false"
})
class CustomServicesApplicationTests {

    @Test
    void contextLoads() {
    }

}
