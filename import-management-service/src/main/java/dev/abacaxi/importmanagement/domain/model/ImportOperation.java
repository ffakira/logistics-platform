package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root representing one spreadsheet-driven import operation.
 *
 * An operation targets exactly one DUIMP. Its items are persisted and queried
 * independently using the operation ID, while this aggregate controls the
 * overall workflow and its validation and registration summaries.
 */
public final class ImportOperation {

    private final UUID id;
    private final ImportMode mode;
    private final Instant createdAt;

    private String declarationNumber;
    private ImportOperationStatus status;
    private SpreadsheetImport spreadsheet;

    private int totalItems;
    private int validItems;
    private int invalidItems;

    private int registeredItems;
    private int registrationFailedItems;

    private Instant validationCompletedAt;
    private Instant registrationStartedAt;
    private Instant registrationCompletedAt;
    private Instant failedAt;

    private String failureReason;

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
     * Existing DUIMPs require a declaration number. New DUIMPs receive their
     * declaration number after the external DUIMP creation workflow.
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

        String normalizedDeclarationNumber = normalizeDeclarationNumber(
                declarationNumber
        );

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
     * Reconstitutes an operation from its persisted state.
     * This must only be used by the persistence layer.
     */
    public static ImportOperation reconstitute(
            UUID id,
            ImportMode mode,
            String declarationNumber,
            Instant createdAt,
            ImportOperationStatus status,
            SpreadsheetImport spreadsheet,
            int totalItems,
            int validItems,
            int invalidItems,
            int registeredItems,
            int registrationFailedItems,
            Instant validationCompletedAt,
            Instant registrationStartedAt,
            Instant registrationCompletedAt,
            Instant failedAt,
            String failureReason
    ) {
        if (id == null || mode == null || createdAt == null || status == null) {
            throw new IllegalArgumentException(
                    "Persisted operation identity and state are required"
            );
        }

        ImportOperation operation = new ImportOperation(
                id, mode, declarationNumber, createdAt
        );

        operation.status = status;
        operation.spreadsheet = spreadsheet;
        operation.totalItems = totalItems;
        operation.validItems = validItems;
        operation.invalidItems = invalidItems;
        operation.registeredItems = registeredItems;
        operation.registrationFailedItems = registrationFailedItems;
        operation.validationCompletedAt = validationCompletedAt;
        operation.registrationStartedAt = registrationStartedAt;
        operation.registrationCompletedAt = registrationCompletedAt;
        operation.failedAt = failedAt;
        operation.failureReason = failureReason;

        return operation;
    }

    /**
     * Associates the original spreadsheet with this operation.
     *
     * @param spreadsheet uploaded spreadsheet metadata
     */
    public void attachSpreadsheet(SpreadsheetImport spreadsheet) {
        requireStatus(
                ImportOperationStatus.DRAFT,
                "A spreadsheet can only be attached to a draft operation"
        );

        if (spreadsheet == null) {
            throw new IllegalArgumentException("Spreadsheet is required");
        }

        if (spreadsheet.uploadedAt().isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "Spreadsheet upload timestamp cannot precede operation creation"
            );
        }

        this.spreadsheet = spreadsheet;
        this.status = ImportOperationStatus.SPREADSHEET_ATTACHED;
    }

    /**
     * Starts validation after a spreadsheet has been attached.
     */
    public void startValidation() {
        requireStatus(
                ImportOperationStatus.SPREADSHEET_ATTACHED,
                "Validation requires an attached spreadsheet"
        );

        this.status = ImportOperationStatus.VALIDATING;
    }

    /**
     * Records the aggregate result after all spreadsheet rows have been
     * validated and their individual results have been persisted.
     *
     * Invalid rows do not prevent validation from completing. If no valid
     * rows remain, the operation completes with errors without entering
     * registration.
     *
     * Existing-DUIMP operations become ready for registration immediately.
     * New-DUIMP operations must first associate the DUIMP created externally.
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
        requireStatus(
                ImportOperationStatus.VALIDATING,
                "Only operations being validated can complete validation"
        );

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

        requireTimestampNotBefore(
                completedAt,
                createdAt,
                "Validation completion timestamp is invalid"
        );

        this.totalItems = totalItems;
        this.validItems = validItems;
        this.invalidItems = invalidItems;
        this.validationCompletedAt = completedAt;

        if (validItems == 0) {
            this.status = ImportOperationStatus.COMPLETED_WITH_ERRORS;
        } else if (mode == ImportMode.EXISTING_DUIMP) {
            this.status = ImportOperationStatus.REGISTRATION_PENDING;
        } else {
            this.status = ImportOperationStatus.VALIDATION_COMPLETED;
        }
    }

    /**
     * Associates the DUIMP created for a new-DUIMP operation.
     *
     * Existing-DUIMP operations already have their declaration number and
     * cannot replace it.
     *
     * @param declarationNumber DUIMP number returned by the external system
     */
    public void associateDeclaration(String declarationNumber) {
        requireStatus(
                ImportOperationStatus.VALIDATION_COMPLETED,
                "A declaration can only be associated after validation"
        );

        if (mode != ImportMode.NEW_DUIMP) {
            throw new IllegalStateException(
                    "A declaration can only be associated with a new-DUIMP operation"
            );
        }

        String normalizedDeclarationNumber =
                normalizeDeclarationNumber(declarationNumber);

        if (normalizedDeclarationNumber == null) {
            throw new IllegalArgumentException(
                    "Declaration number is required"
            );
        }

        this.declarationNumber = normalizedDeclarationNumber;
        this.status = ImportOperationStatus.REGISTRATION_PENDING;
    }

    /**
     * Starts item registration after the operation has a DUIMP association.
     *
     * @param startedAt registration start timestamp
     */
    public void startRegistration(Instant startedAt) {
        requireStatus(
                ImportOperationStatus.REGISTRATION_PENDING,
                "Only operations pending registration can start registration"
        );

        if (declarationNumber == null) {
            throw new IllegalStateException(
                    "A declaration number is required before registration"
            );
        }

        requireTimestampNotBefore(
                startedAt,
                validationCompletedAt,
                "Registration start timestamp is invalid"
        );

        this.registrationStartedAt = startedAt;
        this.status = ImportOperationStatus.REGISTRATION_IN_PROGRESS;
    }

    /**
     * Records the final registration summary after all valid items have
     * reached a terminal registration state.
     *
     * The registered and failed counts must account for every valid item.
     * Validation failures remain separate and are not included in the
     * registration failure count.
     *
     * @param registeredItems number of successfully registered items
     * @param registrationFailedItems number of items whose registration failed
     * @param completedAt registration completion timestamp
     */
    public void completeRegistration(
            int registeredItems,
            int registrationFailedItems,
            Instant completedAt
    ) {
        requireStatus(
                ImportOperationStatus.REGISTRATION_IN_PROGRESS,
                "Only operations in progress can complete registration"
        );

        if (registeredItems < 0 || registrationFailedItems < 0
                || registeredItems + registrationFailedItems != validItems) {
            throw new IllegalArgumentException(
                    "Registration counts must be non-negative and match the valid item count"
            );
        }

        requireTimestampNotBefore(
                completedAt,
                registrationStartedAt,
                "Registration completion timestamp is invalid"
        );

        this.registeredItems = registeredItems;
        this.registrationFailedItems = registrationFailedItems;
        this.registrationCompletedAt = completedAt;

        this.status = invalidItems > 0 || registrationFailedItems > 0
                ? ImportOperationStatus.COMPLETED_WITH_ERRORS
                : ImportOperationStatus.COMPLETED;
    }

    /**
     * Marks an operation as failed before item registration begins.
     *
     * Failures during item registration must be recorded against the
     * individual items so that partial outcomes are not lost.
     *
     * @param reason explanation of the operation-level failure
     * @param failedAt failure timestamp
     */
    public void fail(String reason, Instant failedAt) {
        if (status != ImportOperationStatus.VALIDATING
                && status != ImportOperationStatus.VALIDATION_COMPLETED
                && status != ImportOperationStatus.REGISTRATION_PENDING) {
            throw new IllegalStateException(
                    "Operation cannot fail from its current state"
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Failure reason is required");
        }

        Instant latestKnownTimestamp = validationCompletedAt != null
                ? validationCompletedAt
                : createdAt;

        requireTimestampNotBefore(
                failedAt,
                latestKnownTimestamp,
                "Failure timestamp is invalid"
        );

        this.failureReason = reason.trim();
        this.failedAt = failedAt;
        this.status = ImportOperationStatus.FAILED;
    }

    /**
     * Cancels an operation before registration begins.
     */
    public void cancel() {
        if (status != ImportOperationStatus.DRAFT
                && status != ImportOperationStatus.SPREADSHEET_ATTACHED
                && status != ImportOperationStatus.VALIDATING
                && status != ImportOperationStatus.VALIDATION_COMPLETED
                && status != ImportOperationStatus.REGISTRATION_PENDING) {
            throw new IllegalStateException(
                    "Operation cannot be cancelled from its current state"
            );
        }

        this.status = ImportOperationStatus.CANCELLED;
    }

    private void requireStatus(
            ImportOperationStatus expected,
            String message
    ) {
        if (status != expected) {
            throw new IllegalStateException(message);
        }
    }

    private static void requireTimestampNotBefore(
            Instant timestamp,
            Instant lowerBound,
            String message
    ) {
        if (timestamp == null || timestamp.isBefore(lowerBound)) {
            throw new IllegalArgumentException(message);
        }
    }

    private static String normalizeDeclarationNumber(String declarationNumber) {
        return declarationNumber == null || declarationNumber.isBlank()
                ? null
                : declarationNumber.trim();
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

    public int getRegisteredItems() {
        return registeredItems;
    }

    public int getRegistrationFailedItems() {
        return registrationFailedItems;
    }

    public Instant getValidationCompletedAt() {
        return validationCompletedAt;
    }

    public Instant getRegistrationStartedAt() {
        return registrationStartedAt;
    }

    public Instant getRegistrationCompletedAt() {
        return registrationCompletedAt;
    }

    public Instant getFailedAt() {
        return failedAt;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
