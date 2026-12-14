package dev.abacaxi.siscomexintegration.application.port.in;

public interface ReceiveSiscomexWebhookNotificationUseCase {

    boolean receive(String eventType, String payload);

}
