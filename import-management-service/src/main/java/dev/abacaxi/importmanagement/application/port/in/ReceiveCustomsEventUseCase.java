package dev.abacaxi.importmanagement.application.port.in;

import dev.abacaxi.importmanagement.application.model.CustomsEvent;

public interface ReceiveCustomsEventUseCase {

    boolean receive(CustomsEvent event);
}
