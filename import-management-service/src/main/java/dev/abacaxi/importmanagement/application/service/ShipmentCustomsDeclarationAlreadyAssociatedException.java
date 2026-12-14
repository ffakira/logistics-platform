package dev.abacaxi.importmanagement.application.service;

public class ShipmentCustomsDeclarationAlreadyAssociatedException
        extends RuntimeException {

    public ShipmentCustomsDeclarationAlreadyAssociatedException() {
        super("Customs declaration is already associated with this shipment");
    }
}
