package dev.abacaxi.customservices.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfiguration {

    @Bean
    NewTopic customsDeclarationStatusChangedTopic() {
        return new NewTopic(
                "customs.declaration.status-changed",
                1,
                (short) 1
        );
    }

}
