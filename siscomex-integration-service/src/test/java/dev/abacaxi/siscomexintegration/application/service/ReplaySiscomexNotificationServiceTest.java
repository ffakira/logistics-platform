package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@ExtendWith(MockitoExtension.class)
class ReplaySiscomexNotificationServiceTest {

    private static final String TOPIC = "customs.siscomex.notifications";

    @Mock
    private SpringDataSiscomexWebhookNotificationRepository inboxRepository;

    @Mock
    private SpringDataOutboxEventRepository outboxRepository;

    @Mock
    private JsonMapper jsonMapper;

    private ReplaySiscomexNotificationService service;

    @BeforeEach
    void setUp() {
        service = new ReplaySiscomexNotificationService(
                inboxRepository,
                outboxRepository,
                jsonMapper,
                TOPIC
        );
    }

    @Test
    void shouldQueueReplayForEligibleNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();

        when(inboxRepository.markReplayRequested(
                eq(notificationId),
                any(Instant.class)
        )).thenReturn(1);

        when(jsonMapper.writeValueAsString(any()))
                .thenReturn("{\"notificationId\":\"" + notificationId + "\"}");

        service.replay(notificationId);

        verify(inboxRepository).markReplayRequested(
                eq(notificationId),
                any(Instant.class)
        );

        ArgumentCaptor<OutboxEventEntity> eventCaptor =
                ArgumentCaptor.forClass(OutboxEventEntity.class);

        verify(outboxRepository).save(eventCaptor.capture());
    }

    @Test
    void shouldRejectNotificationThatIsNotEligibleForReplay() {
        UUID notificationId = UUID.randomUUID();

        when(inboxRepository.markReplayRequested(
                eq(notificationId),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                IllegalStateException.class,
                () -> service.replay(notificationId)
        );

        verify(jsonMapper, never()).writeValueAsString(any());
        verify(outboxRepository, never()).save(any(OutboxEventEntity.class));
    }

    @Test
    void shouldFailWhenOutboxEventCannotBePersisted() throws Exception {
        UUID notificationId = UUID.randomUUID();

        when(inboxRepository.markReplayRequested(
                eq(notificationId),
                any(Instant.class)
        )).thenReturn(1);

        when(jsonMapper.writeValueAsString(any()))
                .thenReturn("{\"notificationId\":\"" + notificationId + "\"}");

        when(outboxRepository.save(any(OutboxEventEntity.class)))
                .thenThrow(new RuntimeException("Database unavailable"));

        assertThrows(
                IllegalStateException.class,
                () -> service.replay(notificationId)
        );

        verify(inboxRepository).markReplayRequested(
                eq(notificationId),
                any(Instant.class)
        );

        verify(outboxRepository).save(any(OutboxEventEntity.class));
    }
}
