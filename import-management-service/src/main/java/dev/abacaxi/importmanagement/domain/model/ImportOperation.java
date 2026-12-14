package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root representing one spreadsheet-driven import operation.
 *
 * An operation targets exactly one DUIMP. Its items are persisted and queried
 * independently using the operation ID, while this aggregate controls the
 * overall workflow and validation summary.
 */
public final class ImportOperation {

    private final UUID id;
    private final ImportMode mode;
    private final Instant createdAt;

    private final String declarationNumber;

    private ImportOperationStatus status;
    private SpreadsheetImport spreadsheet;

    private int totalItems;
    private int validItems;
    private int invalidItems;

    private Instant validationCompletedAt;

    private ImportOperation(
            UUID id,
            ImportMode mode,
            String declarationNumber,
            Instant createdAt
    ) {
        this.id = id;
        this.mode = mode;
        this.declarationNumber = declarationNumber;
        this.createdAt = createdAt;
        this.status = ImportOperationStatus.DRAFT;
    }

    /**
     * Creates an import operation targeting one DUIMP.
     *
     * Existing DUIMPs must have a declaration number. New DUIMPs must not
     * have one assigned before the external registration workflow.
     *
     * @param mode whether the operation targets an existing or new DUIMP
     * @param declarationNumber existing DUIMP number, or null for a new DUIMP
     * @param createdAt operation creation timestamp
     * @return a newly created import operation
     */
    public static ImportOperation create(
            ImportMode mode,
            String declarationNumber,
            Instant createdAt
    ) {
        if (mode == null) {
            throw new IllegalArgumentException("Import mode is required");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("Creation timestamp is required");
        }

        String normalizedDeclarationNumber =
                declarationNumber == null || declarationNumber.isBlank()
                        ? null
                        : declarationNumber.trim();

        if (mode == ImportMode.EXISTING_DUIMP
                && normalizedDeclarationNumber == null) {
            throw new IllegalArgumentException(
                    "Declaration number is required for an existing DUIMP"
            );
        }

        if (mode == ImportMode.NEW_DUIMP
                && normalizedDeclarationNumber != null) {
            throw new IllegalArgumentException(
                    "Declaration number must not be provided for a new DUIMP"
            );
        }

        return new ImportOperation(
                UUID.randomUUID(),
                mode,
                normalizedDeclarationNumber,
                createdAt
        );
    }

    /**
     * Associates the original spreadsheet with this operation.
     *
     * @param spreadsheet uploaded spreadsheet metadata
     */
    public void attachSpreadsheet(SpreadsheetImport spreadsheet) {
        if (status != ImportOperationStatus.DRAFT) {
            throw new IllegalStateException(
                    "A spreadsheet can only be attached to a draft operation"
            );
        }

        if (spreadsheet == null) {
            throw new IllegalArgumentException("Spreadsheet is required");
        }

        this.spreadsheet = spreadsheet;
        this.status = ImportOperationStatus.SPREADSHEET_ATTACHED;
    }

    /**
     * Starts validation after a spreadsheet has been attached.
     */
    public void startValidation() {
        if (status != ImportOperationStatus.SPREADSHEET_ATTACHED) {
            throw new IllegalStateException(
                    "Validation requires an attached spreadsheet"
            );
        }

        this.status = ImportOperationStatus.VALIDATING;
    }

    /**
     * Records the aggregate result after all spreadsheet rows have been
     * validated and their individual results have been persisted.
     *
     * Invalid rows do not prevent an operation from completing validation.
     *
     * @param totalItems total number of imported rows
     * @param validItems number of rows that passed validation
     * @param invalidItems number of rows that failed validation
     * @param completedAt validation completion timestamp
     */
    public void completeValidation(
            int totalItems,
            int validItems,
            int invalidItems,
            Instant completedAt
    ) {
        if (status != ImportOperationStatus.VALIDATING) {
            throw new IllegalStateException(
                    "Only operations being validated can complete validation"
            );
        }

        if (totalItems <= 0) {
            throw new IllegalArgumentException(
                    "At least one imported item is required"
            );
        }

        if (validItems < 0 || invalidItems < 0
                || validItems + invalidItems != totalItems) {
            throw new IllegalArgumentException(
                    "Validation counts must be non-negative and match the total"
            );
        }

        if (completedAt == null || completedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "Validation completion timestamp is invalid"
            );
        }

        this.totalItems = totalItems;
        this.validItems = validItems;
        this.invalidItems = invalidItems;
        this.validationCompletedAt = completedAt;
        this.status = ImportOperationStatus.VALIDATION_COMPLETED;
    }

    public UUID getId() {
        return id;
    }

    public ImportMode getMode() {
        return mode;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public ImportOperationStatus getStatus() {
        return status;
    }

    public SpreadsheetImport getSpreadsheet() {
        return spreadsheet;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getValidItems() {
        return validItems;
    }

    public int getInvalidItems() {
        return invalidItems;
    }

    public Instant getValidationCompletedAt() {
        return validationCompletedAt;
    }
}
