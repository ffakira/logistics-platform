package dev.abacaxi.customservices.application.port.in;

public interface ReceiveSiscomexWebhookNotificationUseCase {

    boolean receive(String eventType, String payload);

}
