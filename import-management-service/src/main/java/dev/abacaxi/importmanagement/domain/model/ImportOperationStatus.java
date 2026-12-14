package dev.abacaxi.importmanagement.domain.model;

/**
 * Represents the lifecycle state of a spreadsheet-driven import operation.
 */
public enum ImportOperationStatus {
    DRAFT,
    SPREADSHEET_ATTACHED,
    VALIDATING,
    VALIDATION_COMPLETED,
    REGISTRATION_PENDING,
    REGISTRATION_IN_PROGRESS,
    COMPLETED,
    COMPLETED_WITH_ERRORS,
    FAILED,
    CANCELLED
}
