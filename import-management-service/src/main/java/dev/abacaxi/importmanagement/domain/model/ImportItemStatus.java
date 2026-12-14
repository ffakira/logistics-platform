package dev.abacaxi.importmanagement.domain.model;

/**
 * Represents the processing state of an individual spreadsheet row.
 */
public enum ImportItemStatus {
    RECEIVED,
    VALID,
    INVALID,
    REGISTERING,
    REGISTERED,
    REGISTRATION_FAILED
}
