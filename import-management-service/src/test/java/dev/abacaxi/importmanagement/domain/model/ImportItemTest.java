package dev.abacaxi.importmanagement.domain.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImportItemTest {

    private final UUID operationId = UUID.randomUUID();

    @Test
    void shouldReceiveSpreadsheetRow() {
        ImportItem item = createItem();

        assertEquals(ImportItemStatus.RECEIVED, item.getStatus());
        assertEquals(2, item.getSourceRowNumber());
        assertEquals(operationId, item.getOperationId());
        assertEquals("ITEM-001", item.getSourceData().get("reference"));
    }

    @Test
    void shouldPreserveOriginalSourceData() {
        Map<String, String> sourceData = new LinkedHashMap<>();
        sourceData.put("reference", "ITEM-001");
        sourceData.put("description", null);

        ImportItem item = ImportItem.receive(
                operationId,
                2,
                sourceData
        );

        assertEquals("ITEM-001", item.getSourceData().get("reference"));
        assertNull(item.getSourceData().get("description"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> item.getSourceData().put("reference", "CHANGED")
        );
    }

    @Test
    void shouldMarkItemValidWhenNoErrorsExist() {
        ImportItem item = createItem();

        item.recordValidation(List.of());

        assertEquals(ImportItemStatus.VALID, item.getStatus());
        assertEquals(0, item.getValidationErrors().size());
    }

    @Test
    void shouldMarkItemInvalidWhenErrorsExist() {
        ImportItem item = createItem();

        item.recordValidation(List.of(
                new ImportValidationError(
                        "INVALID_NCM",
                        "ncm",
                        "The supplied NCM is invalid"
                )
        ));

        assertEquals(ImportItemStatus.INVALID, item.getStatus());
        assertEquals(1, item.getValidationErrors().size());
    }

    @Test
    void shouldNotAllowValidatingAnItemMoreThanOnce() {
        ImportItem item = createValidItem();

        assertThrows(
                IllegalStateException.class,
                () -> item.recordValidation(List.of())
        );
    }

    @Test
    void shouldStartRegistrationForValidItem() {
        ImportItem item = createValidItem();

        item.startRegistration();

        assertEquals(ImportItemStatus.REGISTERING, item.getStatus());
        assertNull(item.getRegistrationError());
    }

    @Test
    void shouldNotStartRegistrationForInvalidItem() {
        ImportItem item = createInvalidItem();

        assertThrows(
                IllegalStateException.class,
                item::startRegistration
        );
    }

    @Test
    void shouldCompleteRegistration() {
        ImportItem item = createRegisteringItem();

        item.completeRegistration();

        assertEquals(ImportItemStatus.REGISTERED, item.getStatus());
        assertNull(item.getRegistrationError());
    }

    @Test
    void shouldNotCompleteRegistrationWithoutStartingIt() {
        ImportItem item = createValidItem();

        assertThrows(
                IllegalStateException.class,
                item::completeRegistration
        );
    }

    @Test
    void shouldRecordRegistrationFailure() {
        ImportItem item = createRegisteringItem();

        ImportRegistrationError error = createRegistrationError();

        item.failRegistration(error);

        assertEquals(
                ImportItemStatus.REGISTRATION_FAILED,
                item.getStatus()
        );
        assertEquals(error, item.getRegistrationError());
    }

    @Test
    void shouldRequireErrorDetailsWhenRegistrationFails() {
        ImportItem item = createRegisteringItem();

        assertThrows(
                IllegalArgumentException.class,
                () -> item.failRegistration(null)
        );

        assertEquals(ImportItemStatus.REGISTERING, item.getStatus());
    }

    @Test
    void shouldNotFailRegistrationWithoutStartingIt() {
        ImportItem item = createValidItem();

        assertThrows(
                IllegalStateException.class,
                () -> item.failRegistration(createRegistrationError())
        );
    }

    @Test
    void shouldRetryFailedRegistration() {
        ImportItem item = createFailedRegistrationItem();

        item.retryRegistration();

        assertEquals(ImportItemStatus.REGISTERING, item.getStatus());
        assertNull(item.getRegistrationError());
    }

    @Test
    void shouldNotRetryRegistrationWhenItemHasNotFailed() {
        ImportItem item = createValidItem();

        assertThrows(
                IllegalStateException.class,
                item::retryRegistration
        );
    }

    @Test
    void shouldNotRegisterAnAlreadyRegisteredItemAgain() {
        ImportItem item = createRegisteringItem();

        item.completeRegistration();

        assertThrows(
                IllegalStateException.class,
                item::startRegistration
        );

        assertThrows(
                IllegalStateException.class,
                item::retryRegistration
        );
    }

    private ImportItem createItem() {
        return ImportItem.receive(
                operationId,
                2,
                Map.of(
                        "reference", "ITEM-001",
                        "description", "Electronic component"
                )
        );
    }

    private ImportItem createValidItem() {
        ImportItem item = createItem();
        item.recordValidation(List.of());
        return item;
    }

    private ImportItem createInvalidItem() {
        ImportItem item = createItem();
        item.recordValidation(List.of(
                new ImportValidationError(
                        "INVALID_NCM",
                        "ncm",
                        "The supplied NCM is invalid"
                )
        ));
        return item;
    }

    private ImportItem createRegisteringItem() {
        ImportItem item = createValidItem();
        item.startRegistration();
        return item;
    }

    private ImportItem createFailedRegistrationItem() {
        ImportItem item = createRegisteringItem();
        item.failRegistration(createRegistrationError());
        return item;
    }

    private ImportRegistrationError createRegistrationError() {
        return new ImportRegistrationError(
                "SISCOMEX_REJECTED",
                "The external registration request was rejected"
        );
    }
}
