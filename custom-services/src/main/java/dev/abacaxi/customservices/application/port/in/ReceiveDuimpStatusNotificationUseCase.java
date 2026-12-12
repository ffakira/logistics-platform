package dev.abacaxi.customservices.application.port.in;

import dev.abacaxi.customservices.application.model.StatusNotificationResult;

public interface ReceiveDuimpStatusNotificationUseCase {

    StatusNotificationResult receive(
            String declarationNumber,
            String version,
            String siscomexStatus,
            String occurredAt
    );

}
