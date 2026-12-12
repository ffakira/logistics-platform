package dev.abacaxi.customservices.infrastructure.messaging;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.abacaxi.customservices.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.customservices.infrastructure.persistence.repository.SpringDataOutboxEventRepository;

@Component
public class KafkaOutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaOutboxPublisher.class);

    private final SpringDataOutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaOutboxPublisher(
            SpringDataOutboxEventRepository repository,
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${customs.events.outbox-poll-interval:1000}")
    public void publishPendingEvents() {
        List<OutboxEventEntity> pendingEvents =
                repository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();

        for (OutboxEventEntity event : pendingEvents) {
            try {
                kafkaTemplate.send(
                        event.getTopic(),
                        event.getMessageKey(),
                        event.getPayload()
                ).get(2, TimeUnit.SECONDS);

                event.markPublished();
                repository.save(event);

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;

            } catch (Exception exception) {
                log.error(
                        "Failed to publish outbox event {}",
                        event.getId(),
                        exception
                );

                return;
            }
        }
    }

}
