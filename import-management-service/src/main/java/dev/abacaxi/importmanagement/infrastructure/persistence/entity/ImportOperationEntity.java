package dev.abacaxi.importmanagement.infrastructure.persistence.entity;

import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import dev.abacaxi.importmanagement.domain.model.ImportOperationStatus;
import dev.abacaxi.importmanagement.domain.model.ImportMode;
import dev.abacaxi.importmanagement.domain.model.SpreadsheetImport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "import_operations", schema = "import_management")
public class ImportOperationEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ImportMode mode;

    @Column(name = "declaration_number", length = 100)
    private String declarationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ImportOperationStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(name = "content_type", length = 150)
    private String contentType;

    @Column(name = "spreadsheet_size_bytes")
    private Long spreadsheetSizeBytes;

    @Column(name = "spreadsheet_sha256", length = 64)
    private String spreadsheetSha256;

    @Column(name = "spreadsheet_storage_key", length = 500)
    private String spreadsheetStorageKey;

    @Column(name = "spreadsheet_uploaded_at")
    private Instant spreadsheetUploadedAt;

    @Column(name = "total_items", nullable = false)
    private int totalItems;

    @Column(name = "valid_items", nullable = false)
    private int validItems;

    @Column(name = "invalid_items", nullable = false)
    private int invalidItems;

    @Column(name = "registered_items", nullable = false)
    private int registeredItems;

    @Column(name = "registration_failed_items", nullable = false)
    private int registrationFailedItems;

    @Column(name = "validation_completed_at")
    private Instant validationCompletedAt;

    @Column(name = "registration_started_at")
    private Instant registrationStartedAt;

    @Column(name = "registration_completed_at")
    private Instant registrationCompletedAt;

    @Column(name = "failed_at")
    private Instant failedAt;

    @Column(name = "failure_reason", columnDefinition = "text")
    private String failureReason;

    protected ImportOperationEntity() {
    }

    public static ImportOperationEntity from(ImportOperation operation) {
        ImportOperationEntity entity = new ImportOperationEntity();

        entity.id = operation.getId();
        entity.mode = operation.getMode();
        entity.declarationNumber = operation.getDeclarationNumber();
        entity.status = operation.getStatus();
        entity.createdAt = operation.getCreatedAt();

        entity.totalItems = operation.getTotalItems();
        entity.validItems = operation.getValidItems();
        entity.invalidItems = operation.getInvalidItems();
        entity.registeredItems = operation.getRegisteredItems();
        entity.registrationFailedItems = operation.getRegistrationFailedItems();

        entity.validationCompletedAt = operation.getValidationCompletedAt();
        entity.registrationStartedAt = operation.getRegistrationStartedAt();
        entity.registrationCompletedAt = operation.getRegistrationCompletedAt();
        entity.failedAt = operation.getFailedAt();
        entity.failureReason = operation.getFailureReason();

        SpreadsheetImport spreadsheet = operation.getSpreadsheet();

        if (spreadsheet != null) {
            entity.originalFilename = spreadsheet.originalFilename();
            entity.contentType = spreadsheet.contentType();
            entity.spreadsheetSizeBytes = spreadsheet.sizeBytes();
            entity.spreadsheetSha256 = spreadsheet.sha256();
            entity.spreadsheetStorageKey = spreadsheet.storageKey();
            entity.spreadsheetUploadedAt = spreadsheet.uploadedAt();
        }

        return entity;
    }

    public ImportOperation toDomain() {
        SpreadsheetImport spreadsheet = null;

        if (spreadsheetUploadedAt != null) {
            spreadsheet = new SpreadsheetImport(
                    originalFilename,
                    contentType,
                    spreadsheetSizeBytes,
                    spreadsheetSha256,
                    spreadsheetStorageKey,
                    spreadsheetUploadedAt
            );
        }

        return ImportOperation.reconstitute(
                id,
                mode,
                declarationNumber,
                createdAt,
                status,
                spreadsheet,
                totalItems,
                validItems,
                invalidItems,
                registeredItems,
                registrationFailedItems,
                validationCompletedAt,
                registrationStartedAt,
                registrationCompletedAt,
                failedAt,
                failureReason
        );
    }

    public void updateFrom(ImportOperation operation) {
        ImportOperationEntity updated = from(operation);

        this.declarationNumber = updated.declarationNumber;
        this.status = updated.status;

        this.originalFilename = updated.originalFilename;
        this.contentType = updated.contentType;
        this.spreadsheetSizeBytes = updated.spreadsheetSizeBytes;
        this.spreadsheetSha256 = updated.spreadsheetSha256;
        this.spreadsheetStorageKey = updated.spreadsheetStorageKey;
        this.spreadsheetUploadedAt = updated.spreadsheetUploadedAt;

        this.totalItems = updated.totalItems;
        this.validItems = updated.validItems;
        this.invalidItems = updated.invalidItems;
        this.registeredItems = updated.registeredItems;
        this.registrationFailedItems = updated.registrationFailedItems;

        this.validationCompletedAt = updated.validationCompletedAt;
        this.registrationStartedAt = updated.registrationStartedAt;
        this.registrationCompletedAt = updated.registrationCompletedAt;
        this.failedAt = updated.failedAt;
        this.failureReason = updated.failureReason;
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

    public ImportOperationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
