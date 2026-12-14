package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.JdbcOutboxClaimRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;

@ExtendWith(MockitoExtension.class)
class ClaimOutboxEventsServiceTest {

    @Mock
    private JdbcOutboxClaimRepository claimRepository;

    @Mock
    private SpringDataOutboxEventRepository eventRepository;

    private ClaimOutboxEventsService service;

    @BeforeEach
    void setUp() {
        service = new ClaimOutboxEventsService(
                claimRepository,
                eventRepository
        );
    }

    @Test
    void shouldReturnEmptyBatchWhenNoEventsAreAvailable() {
        when(claimRepository.claim(
                any(UUID.class),
                any(Instant.class),
                any(Instant.class),
                anyInt()
        )).thenReturn(List.of());

        ClaimedOutboxBatch batch = service.claimNextBatch();

        assertEquals(List.of(), batch.events());
        assertEquals(0, batch.events().size());

        verify(claimRepository).claim(
                any(UUID.class),
                any(Instant.class),
                any(Instant.class),
                eq(10)
        );

        verifyNoInteractions(eventRepository);
    }

    @Test
    void shouldLoadClaimedEventsInClaimOrder() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        UUID thirdId = UUID.randomUUID();

        UUID claimId = UUID.randomUUID();

        OutboxEventEntity first = createEvent(firstId);
        OutboxEventEntity second = createEvent(secondId);
        OutboxEventEntity third = createEvent(thirdId);

        when(claimRepository.claim(
                any(UUID.class),
                any(Instant.class),
                any(Instant.class),
                anyInt()
        )).thenReturn(List.of(firstId, secondId, thirdId));

        // Repository results deliberately arrive in a different order.
        when(eventRepository.findAllById(List.of(firstId, secondId, thirdId)))
                .thenReturn(List.of(third, first, second));

        ClaimedOutboxBatch batch = service.claimNextBatch();

        assertEquals(List.of(firstId, secondId, thirdId),
                batch.events().stream()
                        .map(OutboxEventEntity::getId)
                        .toList());

        assertEquals(3, batch.events().size());
        assertEquals(36, batch.claimId().toString().length());

        verify(claimRepository).claim(
                any(UUID.class),
                any(Instant.class),
                any(Instant.class),
                eq(10)
        );

        verify(eventRepository).findAllById(
                List.of(firstId, secondId, thirdId)
        );
    }

    @Test
    void shouldFailWhenClaimedEventCannotBeLoaded() {
        UUID existingId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();

        OutboxEventEntity existingEvent = createEvent(existingId);

        when(claimRepository.claim(
                any(UUID.class),
                any(Instant.class),
                any(Instant.class),
                anyInt()
        )).thenReturn(List.of(existingId, missingId));

        when(eventRepository.findAllById(List.of(existingId, missingId)))
                .thenReturn(List.of(existingEvent));

        assertThrows(
                IllegalStateException.class,
                () -> service.claimNextBatch()
        );
    }

    @Test
    void shouldDelegateMarkPublishedToClaimRepository() {
        UUID eventId = UUID.randomUUID();
        UUID claimId = UUID.randomUUID();

        when(claimRepository.markPublished(
                eq(eventId),
                eq(claimId),
                any(Instant.class)
        )).thenReturn(true);

        boolean published = service.markPublished(eventId, claimId);

        assertEquals(true, published);

        verify(claimRepository).markPublished(
                eq(eventId),
                eq(claimId),
                any(Instant.class)
        );

        verifyNoInteractions(eventRepository);
    }

    @Test
    void shouldReturnFalseWhenClaimRepositoryRejectsPublication() {
        UUID eventId = UUID.randomUUID();
        UUID claimId = UUID.randomUUID();

        when(claimRepository.markPublished(
                eq(eventId),
                eq(claimId),
                any(Instant.class)
        )).thenReturn(false);

        boolean published = service.markPublished(eventId, claimId);

        assertEquals(false, published);
    }

    @Test
    void shouldDelegateClaimReleaseToRepository() {
        UUID eventId = UUID.randomUUID();
        UUID claimId = UUID.randomUUID();

        when(claimRepository.releaseClaim(eventId, claimId))
                .thenReturn(true);

        boolean released = service.releaseClaim(eventId, claimId);

        assertEquals(true, released);

        verify(claimRepository).releaseClaim(eventId, claimId);
        verifyNoInteractions(eventRepository);
    }

    @Test
    void shouldReturnFalseWhenClaimReleaseIsRejected() {
        UUID eventId = UUID.randomUUID();
        UUID claimId = UUID.randomUUID();

        when(claimRepository.releaseClaim(eventId, claimId))
                .thenReturn(false);

        boolean released = service.releaseClaim(eventId, claimId);

        assertEquals(false, released);
    }

    private OutboxEventEntity createEvent(UUID id) {
        return new OutboxEventEntity(
                id,
                UUID.randomUUID(),
                "customs.test.events",
                UUID.randomUUID().toString(),
                "{\"event\":\"test\"}",
                Instant.now()
        );
    }
}
