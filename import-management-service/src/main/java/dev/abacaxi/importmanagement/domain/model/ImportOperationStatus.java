package dev.abacaxi.importmanagement.domain.model;

/**
 * Represents the lifecycle state of an import operation.
 */
public enum ImportOperationStatus {
    DRAFT,
    SPREADSHEET_ATTACHED,
    VALIDATING,
    VALIDATION_COMPLETED
}
