package dev.abacaxi.siscomexintegration.application.port.out;

import dev.abacaxi.siscomexintegration.application.event.DuimpStatusNotificationReceived;

public interface DuimpStatusNotificationPublisher {

    void publish(DuimpStatusNotificationReceived event);
}
