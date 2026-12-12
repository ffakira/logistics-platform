package dev.abacaxi.customservices.application.port.out;

import dev.abacaxi.customservices.application.event.CustomsDeclarationStatusChanged;

public interface CustomsDeclarationEventPublisher {

    void publish(CustomsDeclarationStatusChanged event);

}
