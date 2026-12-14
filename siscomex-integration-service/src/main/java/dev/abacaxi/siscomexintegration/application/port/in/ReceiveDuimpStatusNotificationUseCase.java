package dev.abacaxi.siscomexintegration.application.port.in;

import java.time.Instant;
import java.util.UUID;

public interface ReceiveDuimpStatusNotificationUseCase {

    void receive(
            UUID notificationId,
            Instant receivedAt,
            String declarationNumber,
            String version,
            String siscomexStatus,
            String occurredAt
    );
}
