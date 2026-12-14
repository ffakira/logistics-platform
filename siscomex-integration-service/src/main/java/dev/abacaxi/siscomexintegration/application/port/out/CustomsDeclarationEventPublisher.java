package dev.abacaxi.siscomexintegration.application.port.out;

import dev.abacaxi.siscomexintegration.application.event.CustomsDeclarationStatusChanged;

public interface CustomsDeclarationEventPublisher {

    void publish(CustomsDeclarationStatusChanged event);

}
