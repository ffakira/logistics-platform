package dev.abacaxi.importmanagement.application.port;

import java.util.UUID;

public interface CustomsDeclarationLookup {

    CustomsDeclarationReference findById(UUID declarationId);

    record CustomsDeclarationReference(
            UUID id,
            String type,
            String declarationNumber
    ) {
    }
}
