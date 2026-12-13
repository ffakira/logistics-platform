package dev.abacaxi.customservices.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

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

    @Bean
    NewTopic siscomexNotificationsTopic(
            @Value("${customs.events.siscomex-notifications-topic}")
            String topic
    ) {
        return new NewTopic(topic, 1, (short) 1);
    }

    @Bean
    NewTopic siscomexNotificationsDeadLetterTopic(
            @Value("${customs.events.siscomex-notifications-topic}")
            String topic
    ) {
        return new NewTopic(topic + ".DLT", 1, (short) 1);
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) -> new TopicPartition(
                                record.topic() + ".DLT",
                                record.partition()
                        )
                );

        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(
                        recoverer,
                        new FixedBackOff(1_000L, 5L)
                );

        return errorHandler;
    }
}
