package dev.abacaxi.customservices.application.event;

import java.util.UUID;

public record SiscomexNotificationQueued(
        UUID notificationId
) {
}
