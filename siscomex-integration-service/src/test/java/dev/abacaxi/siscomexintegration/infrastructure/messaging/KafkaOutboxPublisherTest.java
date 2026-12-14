package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;

@ExtendWith(MockitoExtension.class)
class KafkaOutboxPublisherTest {

    @Mock
    private ClaimOutboxEventsService claimService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private KafkaOutboxPublisher publisher;

    private UUID claimId;

    @BeforeEach
    void setUp() {
        publisher = new KafkaOutboxPublisher(claimService, kafkaTemplate);
        claimId = UUID.randomUUID();
    }

    @AfterEach
    void clearInterruptFlag() {
        Thread.interrupted();
    }

    @Test
    void shouldPublishEventAndMarkItAsPublished() {
        OutboxEventEntity event = createEvent();

        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(claimId, List.of(event)));

        when(kafkaTemplate.send(
                event.getTopic(),
                event.getMessageKey(),
                event.getPayload()
        )).thenReturn(CompletableFuture.completedFuture(null));

        when(claimService.markPublished(event.getId(), claimId))
                .thenReturn(true);

        publisher.publishPendingEvents();

        verify(kafkaTemplate).send(
                event.getTopic(),
                event.getMessageKey(),
                event.getPayload()
        );

        verify(claimService).markPublished(event.getId(), claimId);
        verify(claimService, never()).releaseClaim(any(UUID.class), any(UUID.class));
    }

    @Test
    void shouldReleaseClaimWhenKafkaPublicationFails() {
        OutboxEventEntity event = createEvent();

        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(claimId, List.of(event)));

        when(kafkaTemplate.send(
                event.getTopic(),
                event.getMessageKey(),
                event.getPayload()
        )).thenReturn(CompletableFuture.failedFuture(
                new RuntimeException("Kafka unavailable")
        ));

        when(claimService.releaseClaim(event.getId(), claimId))
                .thenReturn(true);

        publisher.publishPendingEvents();

        verify(claimService).releaseClaim(event.getId(), claimId);
        verify(claimService, never()).markPublished(any(UUID.class), any(UUID.class));
    }

    @Test
    void shouldStopPublishingBatchWhenAnEventFails() {
        OutboxEventEntity firstEvent = createEvent();
        OutboxEventEntity secondEvent = createEvent();

        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(
                        claimId,
                        List.of(firstEvent, secondEvent)
                ));

        when(kafkaTemplate.send(
                firstEvent.getTopic(),
                firstEvent.getMessageKey(),
                firstEvent.getPayload()
        )).thenReturn(CompletableFuture.failedFuture(
                new RuntimeException("Kafka unavailable")
        ));

        when(claimService.releaseClaim(firstEvent.getId(), claimId))
                .thenReturn(true);

        publisher.publishPendingEvents();

        verify(kafkaTemplate).send(
                firstEvent.getTopic(),
                firstEvent.getMessageKey(),
                firstEvent.getPayload()
        );

        verify(kafkaTemplate, never()).send(
                secondEvent.getTopic(),
                secondEvent.getMessageKey(),
                secondEvent.getPayload()
        );

        verify(claimService).releaseClaim(firstEvent.getId(), claimId);
        verify(claimService, never()).markPublished(any(UUID.class), any(UUID.class));
    }

    @Test
    void shouldNotContinueWhenClaimOwnershipIsLostAfterPublication() {
        OutboxEventEntity event = createEvent();

        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(claimId, List.of(event)));

        when(kafkaTemplate.send(
                event.getTopic(),
                event.getMessageKey(),
                event.getPayload()
        )).thenReturn(CompletableFuture.completedFuture(null));

        when(claimService.markPublished(event.getId(), claimId))
                .thenReturn(false);

        publisher.publishPendingEvents();

        verify(claimService).markPublished(event.getId(), claimId);
        verify(claimService, never()).releaseClaim(any(UUID.class), any(UUID.class));
    }

    @Test
    void shouldReturnWhenThereAreNoEventsToPublish() {
        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(claimId, List.of()));

        publisher.publishPendingEvents();

        verify(claimService).claimNextBatch();
        verifyNoKafkaPublication();
    }

    @Test
    void shouldNotPropagateExceptionWhenClaimReleaseFails() {
        OutboxEventEntity event = createEvent();

        when(claimService.claimNextBatch())
                .thenReturn(new ClaimedOutboxBatch(claimId, List.of(event)));

        when(kafkaTemplate.send(
                event.getTopic(),
                event.getMessageKey(),
                event.getPayload()
        )).thenReturn(CompletableFuture.failedFuture(
                new RuntimeException("Kafka unavailable")
        ));

        when(claimService.releaseClaim(event.getId(), claimId))
                .thenThrow(new RuntimeException("Database unavailable"));

        publisher.publishPendingEvents();

        verify(claimService).releaseClaim(event.getId(), claimId);
        verify(claimService, never()).markPublished(any(UUID.class), any(UUID.class));
    }

    private OutboxEventEntity createEvent() {
        return new OutboxEventEntity(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "customs.test.events",
                UUID.randomUUID().toString(),
                "{\"event\":\"test\"}",
                java.time.Instant.now()
        );
    }

    private void verifyNoKafkaPublication() {
        verify(kafkaTemplate, never()).send(
                any(String.class),
                any(String.class),
                any(String.class)
        );
    }
}
