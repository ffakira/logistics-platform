package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@ExtendWith(MockitoExtension.class)
class RecordSiscomexNotificationFailureServiceTest {

    @Mock
    private SpringDataSiscomexWebhookNotificationRepository repository;

    private RecordSiscomexNotificationFailureService service;

    @BeforeEach
    void setUp() {
        service = new RecordSiscomexNotificationFailureService(repository);
    }

    @Test
    void shouldRecordNotificationFailure() {
        UUID notificationId = UUID.randomUUID();
        String failureReason = "Notification processing exhausted retries";

        when(repository.markDeadLettered(
                eq(notificationId),
                eq(failureReason),
                any(Instant.class)
        )).thenReturn(1);

        service.record(notificationId, failureReason);

        verify(repository).markDeadLettered(
                eq(notificationId),
                eq(failureReason),
                any(Instant.class)
        );
    }

    @Test
    void shouldFailWhenNotificationCannotBeMarkedAsDeadLettered() {
        UUID notificationId = UUID.randomUUID();
        String failureReason = "Notification processing failed";

        when(repository.markDeadLettered(
                eq(notificationId),
                eq(failureReason),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                IllegalStateException.class,
                () -> service.record(notificationId, failureReason)
        );
    }
}
