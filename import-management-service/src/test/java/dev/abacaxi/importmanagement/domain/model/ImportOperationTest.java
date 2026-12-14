package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImportOperationTest {

    private static final Instant CREATED_AT =
            Instant.parse("2026-12-14T10:00:00Z");

    private static final Instant VALIDATED_AT =
            Instant.parse("2026-12-14T10:10:00Z");

    @Test
    void shouldCreateOperationForNewDuimp() {
        ImportOperation operation = ImportOperation.create(
                ImportMode.NEW_DUIMP,
                null,
                CREATED_AT
        );

        assertEquals(ImportMode.NEW_DUIMP, operation.getMode());
        assertEquals(ImportOperationStatus.DRAFT, operation.getStatus());
        assertNull(operation.getDeclarationNumber());
    }

    @Test
    void shouldCreateOperationForExistingDuimp() {
        ImportOperation operation = ImportOperation.create(
                ImportMode.EXISTING_DUIMP,
                "  26BR0000042148-1  ",
                CREATED_AT
        );

        assertEquals(
                "26BR0000042148-1",
                operation.getDeclarationNumber()
        );
    }

    @Test
    void shouldRequireDeclarationNumberForExistingDuimp() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ImportOperation.create(
                        ImportMode.EXISTING_DUIMP,
                        null,
                        CREATED_AT
                )
        );
    }

    @Test
    void shouldRejectDeclarationNumberForNewDuimp() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ImportOperation.create(
                        ImportMode.NEW_DUIMP,
                        "26BR0000042148-1",
                        CREATED_AT
                )
        );
    }

    @Test
    void shouldAttachSpreadsheetToDraftOperation() {
        ImportOperation operation = createOperation();

        operation.attachSpreadsheet(createSpreadsheet());

        assertEquals(
                ImportOperationStatus.SPREADSHEET_ATTACHED,
                operation.getStatus()
        );

        assertEquals(
                "operation.xlsx",
                operation.getSpreadsheet().originalFilename()
        );
    }

    @Test
    void shouldNotAllowReplacingAttachedSpreadsheet() {
        ImportOperation operation = createOperation();

        operation.attachSpreadsheet(createSpreadsheet());

        assertThrows(
                IllegalStateException.class,
                () -> operation.attachSpreadsheet(createSpreadsheet())
        );
    }

    @Test
    void shouldRequireSpreadsheetBeforeStartingValidation() {
        ImportOperation operation = createOperation();

        assertThrows(
                IllegalStateException.class,
                operation::startValidation
        );
    }

    @Test
    void shouldCompleteValidationWithValidAndInvalidItems() {
        ImportOperation operation = createOperation();

        operation.attachSpreadsheet(createSpreadsheet());
        operation.startValidation();

        operation.completeValidation(
                75,
                70,
                5,
                VALIDATED_AT
        );

        assertEquals(
                ImportOperationStatus.VALIDATION_COMPLETED,
                operation.getStatus()
        );

        assertEquals(75, operation.getTotalItems());
        assertEquals(70, operation.getValidItems());
        assertEquals(5, operation.getInvalidItems());
        assertEquals(VALIDATED_AT, operation.getValidationCompletedAt());
    }

    @Test
    void shouldRejectInconsistentValidationCounts() {
        ImportOperation operation = createValidatingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeValidation(
                        75,
                        70,
                        4,
                        VALIDATED_AT
                )
        );
    }

    @Test
    void shouldRejectValidationWithoutItems() {
        ImportOperation operation = createValidatingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeValidation(
                        0,
                        0,
                        0,
                        VALIDATED_AT
                )
        );
    }

    @Test
    void shouldNotCompleteValidationMoreThanOnce() {
        ImportOperation operation = createValidatingOperation();

        operation.completeValidation(2, 2, 0, VALIDATED_AT);

        assertThrows(
                IllegalStateException.class,
                () -> operation.completeValidation(2, 2, 0, VALIDATED_AT)
        );
    }

    private ImportOperation createOperation() {
        return ImportOperation.create(
                ImportMode.NEW_DUIMP,
                null,
                CREATED_AT
        );
    }

    private ImportOperation createValidatingOperation() {
        ImportOperation operation = createOperation();
        operation.attachSpreadsheet(createSpreadsheet());
        operation.startValidation();
        return operation;
    }

    private SpreadsheetImport createSpreadsheet() {
        return new SpreadsheetImport(
                "operation.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                1024,
                "a".repeat(64),
                "imports/operation.xlsx",
                CREATED_AT
        );
    }
}
