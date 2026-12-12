package dev.abacaxi.customservices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import dev.abacaxi.customservices.infrastructure.siscomex.configuration.SiscomexProperties;
import dev.abacaxi.customservices.infrastructure.siscomex.configuration.SiscomexWebhookProperties;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({
        SiscomexProperties.class,
        SiscomexWebhookProperties.class
})
public class CustomServicesApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomServicesApplication.class, args);
    }

}
