package dev.abacaxi.siscomexintegration.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.siscomexintegration.application.event.DuimpStatusNotificationReceived;
import dev.abacaxi.siscomexintegration.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.DuimpStatusNotificationPublisher;

public class ReceiveDuimpStatusNotificationService
        implements ReceiveDuimpStatusNotificationUseCase {

    private final DuimpStatusNotificationPublisher publisher;

    public ReceiveDuimpStatusNotificationService(
            DuimpStatusNotificationPublisher publisher
    ) {
        this.publisher = publisher;
    }

    @Override
    @Transactional
    public void receive(
            UUID notificationId,
            Instant receivedAt,
            String declarationNumber,
            String version,
            String siscomexStatus,
            String occurredAt
    ) {
        publisher.publish(new DuimpStatusNotificationReceived(
                notificationId,
                declarationNumber,
                version,
                siscomexStatus,
                occurredAt,
                receivedAt
        ));
    }
}
