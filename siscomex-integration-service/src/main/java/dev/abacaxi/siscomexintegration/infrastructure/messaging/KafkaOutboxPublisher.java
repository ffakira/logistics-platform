package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;

@Component
public class KafkaOutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaOutboxPublisher.class);

    private static final long SEND_TIMEOUT_SECONDS = 2;

    private final ClaimOutboxEventsService claimService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaOutboxPublisher(
            ClaimOutboxEventsService claimService,
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.claimService = claimService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${customs.events.outbox-poll-interval:1000}")
    public void publishPendingEvents() {
        ClaimedOutboxBatch batch = claimService.claimNextBatch();

        for (OutboxEventEntity event : batch.events()) {
            try {
                kafkaTemplate.send(
                        event.getTopic(),
                        event.getMessageKey(),
                        event.getPayload()
                ).get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            } catch (InterruptedException exception) {
                releaseClaimSafely(event, batch.claimId());

                Thread.currentThread().interrupt();
                return;

            } catch (Exception exception) {
                log.error(
                        "Failed to publish outbox event {}",
                        event.getId(),
                        exception
                );

                releaseClaimSafely(event, batch.claimId());
                return;
            }

            boolean published = claimService.markPublished(
                    event.getId(),
                    batch.claimId()
            );

            if (!published) {
                log.error(
                        "Kafka acknowledged outbox event {}, but publisher no longer owns its claim",
                        event.getId()
                );

                return;
            }

            log.debug(
                    "Published outbox event {} to topic {}",
                    event.getId(),
                    event.getTopic()
            );
        }
    }

    private void releaseClaimSafely(
            OutboxEventEntity event,
            java.util.UUID claimId
    ) {
        try {
            boolean released = claimService.releaseClaim(
                    event.getId(),
                    claimId
            );

            if (!released) {
                log.warn(
                        "Could not release claim for outbox event {} because ownership was lost",
                        event.getId()
                );
            }

        } catch (Exception exception) {
            log.error(
                    "Failed to release claim for outbox event {}. It will become available after lease expiration.",
                    event.getId(),
                    exception
            );
        }
    }
}
