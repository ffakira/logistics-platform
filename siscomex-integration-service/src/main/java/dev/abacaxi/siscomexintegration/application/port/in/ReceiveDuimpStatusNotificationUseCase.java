package dev.abacaxi.siscomexintegration.application.port.in;

import dev.abacaxi.siscomexintegration.application.model.StatusNotificationResult;

public interface ReceiveDuimpStatusNotificationUseCase {

    StatusNotificationResult receive(
            String declarationNumber,
            String version,
            String siscomexStatus,
            String occurredAt
    );

}
