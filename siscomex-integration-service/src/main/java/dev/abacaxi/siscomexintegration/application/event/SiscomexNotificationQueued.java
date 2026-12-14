package dev.abacaxi.siscomexintegration.application.event;

import java.util.UUID;

public record SiscomexNotificationQueued(
        UUID notificationId
) {
}
