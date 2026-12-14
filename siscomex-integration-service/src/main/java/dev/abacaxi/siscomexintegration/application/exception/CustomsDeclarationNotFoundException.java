package dev.abacaxi.siscomexintegration.application.exception;

import java.util.UUID;

public class CustomsDeclarationNotFoundException extends RuntimeException {

    public CustomsDeclarationNotFoundException(UUID id) {
        super("Customs declaration not found: " + id);
    }

}
