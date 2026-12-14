package dev.abacaxi.importmanagement.application.service;

import java.util.UUID;

public class CustomsDeclarationNotFoundException extends RuntimeException {

    public CustomsDeclarationNotFoundException(UUID declarationId) {
        super("Customs declaration not found: " + declarationId);
    }
}
