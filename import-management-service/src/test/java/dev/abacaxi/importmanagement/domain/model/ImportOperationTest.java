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

    private static final Instant REGISTRATION_STARTED_AT =
            Instant.parse("2026-12-14T10:15:00Z");

    private static final Instant REGISTRATION_COMPLETED_AT =
            Instant.parse("2026-12-14T10:30:00Z");

    private static final String DECLARATION_NUMBER = "26BR0000042148-1";

    @Test
    void shouldCreateOperationForNewDuimp() {
        ImportOperation operation = createNewDuimpOperation();

        assertEquals(ImportMode.NEW_DUIMP, operation.getMode());
        assertEquals(ImportOperationStatus.DRAFT, operation.getStatus());
        assertNull(operation.getDeclarationNumber());
    }

    @Test
    void shouldCreateOperationForExistingDuimp() {
        ImportOperation operation = ImportOperation.create(
                ImportMode.EXISTING_DUIMP,
                "  " + DECLARATION_NUMBER + "  ",
                CREATED_AT
        );

        assertEquals(
                DECLARATION_NUMBER,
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
                        DECLARATION_NUMBER,
                        CREATED_AT
                )
        );
    }

    @Test
    void shouldRequireMode() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ImportOperation.create(null, null, CREATED_AT)
        );
    }

    @Test
    void shouldRequireCreationTimestamp() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ImportOperation.create(ImportMode.NEW_DUIMP, null, null)
        );
    }

    @Test
    void shouldAttachSpreadsheetToDraftOperation() {
        ImportOperation operation = createNewDuimpOperation();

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
        ImportOperation operation = createNewDuimpOperation();

        operation.attachSpreadsheet(createSpreadsheet());

        assertThrows(
                IllegalStateException.class,
                () -> operation.attachSpreadsheet(createSpreadsheet())
        );
    }

    @Test
    void shouldRequireSpreadsheetBeforeStartingValidation() {
        ImportOperation operation = createNewDuimpOperation();

        assertThrows(
                IllegalStateException.class,
                operation::startValidation
        );
    }

    @Test
    void shouldCompleteValidationForExistingDuimp() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 75, 70, 5);

        assertEquals(
                ImportOperationStatus.REGISTRATION_PENDING,
                operation.getStatus()
        );

        assertEquals(75, operation.getTotalItems());
        assertEquals(70, operation.getValidItems());
        assertEquals(5, operation.getInvalidItems());
        assertEquals(VALIDATED_AT, operation.getValidationCompletedAt());
    }

    @Test
    void shouldCompleteValidationForNewDuimpWithoutStartingRegistration() {
        ImportOperation operation = createNewDuimpOperation();
        validate(operation, 75, 70, 5);

        assertEquals(
                ImportOperationStatus.VALIDATION_COMPLETED,
                operation.getStatus()
        );

        assertNull(operation.getDeclarationNumber());
    }

    @Test
    void shouldCompleteWithErrorsWhenNoItemsAreValid() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 0, 10);

        assertEquals(
                ImportOperationStatus.COMPLETED_WITH_ERRORS,
                operation.getStatus()
        );

        assertEquals(0, operation.getValidItems());
        assertEquals(10, operation.getInvalidItems());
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
    void shouldRejectValidationTimestampBeforeCreation() {
        ImportOperation operation = createValidatingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeValidation(
                        2,
                        2,
                        0,
                        CREATED_AT.minusSeconds(1)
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

    @Test
    void shouldAssociateDeclarationWithNewDuimpOperation() {
        ImportOperation operation = createNewDuimpOperation();
        validate(operation, 10, 10, 0);

        operation.associateDeclaration(DECLARATION_NUMBER);

        assertEquals(
                DECLARATION_NUMBER,
                operation.getDeclarationNumber()
        );
        assertEquals(
                ImportOperationStatus.REGISTRATION_PENDING,
                operation.getStatus()
        );
    }

    @Test
    void shouldNormalizeAssociatedDeclarationNumber() {
        ImportOperation operation = createNewDuimpOperation();
        validate(operation, 10, 10, 0);

        operation.associateDeclaration("  " + DECLARATION_NUMBER + "  ");

        assertEquals(
                DECLARATION_NUMBER,
                operation.getDeclarationNumber()
        );
    }

    @Test
    void shouldRequireDeclarationNumberWhenAssociatingNewDuimp() {
        ImportOperation operation = createNewDuimpOperation();
        validate(operation, 10, 10, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.associateDeclaration("  ")
        );
    }

    @Test
    void shouldNotAssociateDeclarationBeforeValidationCompletes() {
        ImportOperation operation = createNewDuimpOperation();

        assertThrows(
                IllegalStateException.class,
                () -> operation.associateDeclaration(DECLARATION_NUMBER)
        );
    }

    @Test
    void shouldNotReplaceDeclarationOnExistingDuimpOperation() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 10, 0);

        assertThrows(
                IllegalStateException.class,
                () -> operation.associateDeclaration("26BR0000000000-0")
        );

        assertEquals(
                DECLARATION_NUMBER,
                operation.getDeclarationNumber()
        );
    }

    @Test
    void shouldStartRegistrationForExistingDuimp() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 10, 0);

        operation.startRegistration(REGISTRATION_STARTED_AT);

        assertEquals(
                ImportOperationStatus.REGISTRATION_IN_PROGRESS,
                operation.getStatus()
        );
        assertEquals(
                REGISTRATION_STARTED_AT,
                operation.getRegistrationStartedAt()
        );
    }

    @Test
    void shouldRequireDeclarationAssociationBeforeStartingNewDuimpRegistration() {
        ImportOperation operation = createNewDuimpOperation();
        validate(operation, 10, 10, 0);

        assertThrows(
                IllegalStateException.class,
                () -> operation.startRegistration(REGISTRATION_STARTED_AT)
        );
    }

    @Test
    void shouldRejectRegistrationStartBeforeValidationCompletion() {
        ImportOperation operation = createExistingDuimpOperation();

        assertThrows(
                IllegalStateException.class,
                () -> operation.startRegistration(REGISTRATION_STARTED_AT)
        );
    }

    @Test
    void shouldRejectRegistrationStartBeforeValidationTimestamp() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 10, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.startRegistration(
                        VALIDATED_AT.minusSeconds(1)
                )
        );
    }

    @Test
    void shouldCompleteRegistrationSuccessfully() {
        ImportOperation operation = createRegisteringExistingOperation();

        operation.completeRegistration(
                10,
                0,
                REGISTRATION_COMPLETED_AT
        );

        assertEquals(
                ImportOperationStatus.COMPLETED,
                operation.getStatus()
        );
        assertEquals(10, operation.getRegisteredItems());
        assertEquals(0, operation.getRegistrationFailedItems());
        assertEquals(
                REGISTRATION_COMPLETED_AT,
                operation.getRegistrationCompletedAt()
        );
    }

    @Test
    void shouldCompleteRegistrationWithPartialErrors() {
        ImportOperation operation = createRegisteringExistingOperation();

        operation.completeRegistration(
                7,
                3,
                REGISTRATION_COMPLETED_AT
        );

        assertEquals(
                ImportOperationStatus.COMPLETED_WITH_ERRORS,
                operation.getStatus()
        );
        assertEquals(7, operation.getRegisteredItems());
        assertEquals(3, operation.getRegistrationFailedItems());
    }

    @Test
    void shouldReportValidationErrorsEvenWhenAllValidItemsRegister() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 8, 2);
        operation.startRegistration(REGISTRATION_STARTED_AT);

        operation.completeRegistration(
                8,
                0,
                REGISTRATION_COMPLETED_AT
        );

        assertEquals(
                ImportOperationStatus.COMPLETED_WITH_ERRORS,
                operation.getStatus()
        );
        assertEquals(2, operation.getInvalidItems());
        assertEquals(0, operation.getRegistrationFailedItems());
        assertEquals(8, operation.getRegisteredItems());
    }

    @Test
    void shouldRejectRegistrationCountsThatDoNotMatchValidItems() {
        ImportOperation operation = createRegisteringExistingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeRegistration(
                        7,
                        2,
                        REGISTRATION_COMPLETED_AT
                )
        );
    }

    @Test
    void shouldRejectNegativeRegistrationCounts() {
        ImportOperation operation = createRegisteringExistingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeRegistration(
                        -1,
                        11,
                        REGISTRATION_COMPLETED_AT
                )
        );
    }

    @Test
    void shouldRejectRegistrationCompletionBeforeStart() {
        ImportOperation operation = createRegisteringExistingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.completeRegistration(
                        10,
                        0,
                        REGISTRATION_STARTED_AT.minusSeconds(1)
                )
        );
    }

    @Test
    void shouldNotCompleteRegistrationMoreThanOnce() {
        ImportOperation operation = createRegisteringExistingOperation();

        operation.completeRegistration(
                10,
                0,
                REGISTRATION_COMPLETED_AT
        );

        assertThrows(
                IllegalStateException.class,
                () -> operation.completeRegistration(
                        10,
                        0,
                        REGISTRATION_COMPLETED_AT
                )
        );
    }

    @Test
    void shouldFailOperationBeforeRegistrationStarts() {
        ImportOperation operation = createValidatingOperation();

        operation.fail(
                "Spreadsheet validation infrastructure failed",
                VALIDATED_AT
        );

        assertEquals(ImportOperationStatus.FAILED, operation.getStatus());
        assertEquals(
                "Spreadsheet validation infrastructure failed",
                operation.getFailureReason()
        );
        assertEquals(VALIDATED_AT, operation.getFailedAt());
    }

    @Test
    void shouldRequireFailureReason() {
        ImportOperation operation = createValidatingOperation();

        assertThrows(
                IllegalArgumentException.class,
                () -> operation.fail("  ", VALIDATED_AT)
        );
    }

    @Test
    void shouldNotFailOperationDuringItemRegistration() {
        ImportOperation operation = createRegisteringExistingOperation();

        assertThrows(
                IllegalStateException.class,
                () -> operation.fail(
                        "Registration interrupted",
                        REGISTRATION_COMPLETED_AT
                )
        );
    }

    @Test
    void shouldCancelDraftOperation() {
        ImportOperation operation = createNewDuimpOperation();

        operation.cancel();

        assertEquals(ImportOperationStatus.CANCELLED, operation.getStatus());
    }

    @Test
    void shouldNotCancelOperationAfterRegistrationStarts() {
        ImportOperation operation = createRegisteringExistingOperation();

        assertThrows(
                IllegalStateException.class,
                operation::cancel
        );
    }

    private ImportOperation createNewDuimpOperation() {
        return ImportOperation.create(
                ImportMode.NEW_DUIMP,
                null,
                CREATED_AT
        );
    }

    private ImportOperation createExistingDuimpOperation() {
        return ImportOperation.create(
                ImportMode.EXISTING_DUIMP,
                DECLARATION_NUMBER,
                CREATED_AT
        );
    }

    private ImportOperation createValidatingOperation() {
        ImportOperation operation = createNewDuimpOperation();
        operation.attachSpreadsheet(createSpreadsheet());
        operation.startValidation();
        return operation;
    }

    private ImportOperation createRegisteringExistingOperation() {
        ImportOperation operation = createExistingDuimpOperation();
        validate(operation, 10, 10, 0);
        operation.startRegistration(REGISTRATION_STARTED_AT);
        return operation;
    }

    private void validate(
            ImportOperation operation,
            int totalItems,
            int validItems,
            int invalidItems
    ) {
        if (operation.getStatus() == ImportOperationStatus.DRAFT) {
            operation.attachSpreadsheet(createSpreadsheet());
        }

        operation.startValidation();
        operation.completeValidation(
                totalItems,
                validItems,
                invalidItems,
                VALIDATED_AT
        );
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
