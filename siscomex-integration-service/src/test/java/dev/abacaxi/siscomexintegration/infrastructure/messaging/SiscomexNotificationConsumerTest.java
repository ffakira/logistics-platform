package dev.abacaxi.siscomexintegration.infrastructure.messaging;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.model.StatusNotificationResult;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.domain.model.SiscomexWebhookNotificationStatus;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.SiscomexWebhookNotificationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataSiscomexWebhookNotificationRepository;

@ExtendWith(MockitoExtension.class)
class SiscomexNotificationConsumerTest {

    private static final String PAYLOAD = """
            {
              "identificacao": {
                "numero": "TEST-DUIMP-001",
                "versao": "0000"
              },
              "situacaoDuimp": "REGISTRADA_AGUARDANDO_CANAL",
              "dataEvento": "2026-12-13T14:00:00Z"
            }
            """;

    @Mock
    private SpringDataSiscomexWebhookNotificationRepository repository;

    @Mock
    private ReceiveDuimpStatusNotificationUseCase receiveStatusNotification;

    @InjectMocks
    private SiscomexNotificationConsumer consumer;

    private JsonMapper jsonMapper;

    private UUID notificationId;

    @BeforeEach
    void setUp() {
        jsonMapper = JsonMapper.builder().build();
        notificationId = UUID.randomUUID();

        consumer = new SiscomexNotificationConsumer(
                repository,
                receiveStatusNotification,
                jsonMapper
        );
    }

    @Test
    void shouldIgnoreAlreadyProcessedNotification() {
        SiscomexWebhookNotificationEntity notification = createNotification();
        notification.markProcessed();

        when(repository.findByIdForUpdate(notificationId))
                .thenReturn(Optional.of(notification));

        consumer.consume(createMessage());

        verify(receiveStatusNotification, never())
                .receive(
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString()
                );

        verify(repository, never()).save(notification);

        assertEquals(
                SiscomexWebhookNotificationStatus.PROCESSED,
                notification.getStatus()
        );
    }

    @Test
    void shouldProcessReceivedNotificationAndMarkItAsProcessed() {
        SiscomexWebhookNotificationEntity notification = createNotification();

        when(repository.findByIdForUpdate(notificationId))
                .thenReturn(Optional.of(notification));

        when(receiveStatusNotification.receive(
                "TEST-DUIMP-001",
                "0000",
                "REGISTRADA_AGUARDANDO_CANAL",
                "2026-12-13T14:00:00Z"
        )).thenReturn(StatusNotificationResult.UPDATED);

        consumer.consume(createMessage());

        assertEquals(
                SiscomexWebhookNotificationStatus.PROCESSED,
                notification.getStatus()
        );

        verify(receiveStatusNotification).receive(
                "TEST-DUIMP-001",
                "0000",
                "REGISTRADA_AGUARDANDO_CANAL",
                "2026-12-13T14:00:00Z"
        );

        verify(repository).save(notification);
    }

    @Test
    void shouldFailWhenNotificationDoesNotExist() {
        when(repository.findByIdForUpdate(notificationId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(createMessage())
        );

        verify(receiveStatusNotification, never())
                .receive(
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString()
                );

        verify(repository, never())
                .save(org.mockito.ArgumentMatchers.any());
    }

    private SiscomexWebhookNotificationEntity createNotification() {
        return new SiscomexWebhookNotificationEntity(
                notificationId,
                "dimp-situacao-import",
                "test-event-hash",
                PAYLOAD,
                Instant.parse("2026-12-13T13:59:00Z")
        );
    }

    private String createMessage() {
        return """
                {
                  "notificationId": "%s"
                }
                """.formatted(notificationId);
    }
}
