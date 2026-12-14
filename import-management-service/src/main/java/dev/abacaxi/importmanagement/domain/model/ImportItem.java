package dev.abacaxi.importmanagement.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Represents one row imported from the original spreadsheet.
 *
 * Each item retains its source row number and original cell values so that
 * validation errors can be traced back to the uploaded document.
 */
public final class ImportItem {

    private final UUID id;
    private final UUID operationId;
    private final int sourceRowNumber;
    private final Map<String, String> sourceData;

    private ImportItemStatus status;
    private List<ImportValidationError> validationErrors;

    private ImportItem(
            UUID id,
            UUID operationId,
            int sourceRowNumber,
            Map<String, String> sourceData
    ) {
        this.id = id;
        this.operationId = operationId;
        this.sourceRowNumber = sourceRowNumber;
        this.sourceData = Collections.unmodifiableMap(
                new LinkedHashMap<>(sourceData)
        );
        this.status = ImportItemStatus.RECEIVED;
        this.validationErrors = List.of();
    }

    /**
     * Creates an item from an original spreadsheet row.
     *
     * @param operationId owning import operation
     * @param sourceRowNumber one-based spreadsheet row number
     * @param sourceData original spreadsheet headers and cell values
     * @return a newly received import item
     */
    public static ImportItem receive(
            UUID operationId,
            int sourceRowNumber,
            Map<String, String> sourceData
    ) {
        if (operationId == null) {
            throw new IllegalArgumentException("Import operation ID is required");
        }

        if (sourceRowNumber < 1) {
            throw new IllegalArgumentException("Source row number must be positive");
        }

        if (sourceData == null || sourceData.isEmpty()) {
            throw new IllegalArgumentException("Source row data is required");
        }

        if (sourceData.keySet().stream().anyMatch(
                key -> key == null || key.isBlank()
        )) {
            throw new IllegalArgumentException("Source data headers must not be blank");
        }

        return new ImportItem(
                UUID.randomUUID(),
                operationId,
                sourceRowNumber,
                sourceData
        );
    }

    /**
     * Records the result of validating this spreadsheet row.
     *
     * An item can only be validated once. Revalidation should be modelled
     * explicitly as a later operation rather than silently overwriting history.
     *
     * @param errors validation errors found for this row
     */
    public void recordValidation(List<ImportValidationError> errors) {
        if (status != ImportItemStatus.RECEIVED) {
            throw new IllegalStateException(
                    "Only received items can be validated"
            );
        }

        if (errors == null) {
            throw new IllegalArgumentException("Validation errors are required");
        }

        this.validationErrors = List.copyOf(errors);
        this.status = errors.isEmpty()
                ? ImportItemStatus.VALID
                : ImportItemStatus.INVALID;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public int getSourceRowNumber() {
        return sourceRowNumber;
    }

    public Map<String, String> getSourceData() {
        return sourceData;
    }

    public ImportItemStatus getStatus() {
        return status;
    }

    public List<ImportValidationError> getValidationErrors() {
        return validationErrors;
    }
}