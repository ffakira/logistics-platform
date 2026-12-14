package dev.abacaxi.siscomexintegration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexProperties;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexWebhookProperties;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({
        SiscomexProperties.class,
        SiscomexWebhookProperties.class
})
public class SiscomexIntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(SiscomexIntegrationApplication.class, args);
    }

}
