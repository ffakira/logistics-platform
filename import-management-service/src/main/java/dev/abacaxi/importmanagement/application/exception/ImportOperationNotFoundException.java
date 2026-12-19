package dev.abacaxi.importmanagement.application.exception;

import java.util.UUID;

public class ImportOperationNotFoundException extends RuntimeException {

    public ImportOperationNotFoundException(UUID operationId) {
        super("Import operation not found: " + operationId);
    }
}
