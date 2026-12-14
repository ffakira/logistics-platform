package dev.abacaxi.importmanagement.domain.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        assertEquals(null, item.getSourceData().get("description"));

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
        ImportItem item = createItem();

        item.recordValidation(List.of());

        assertThrows(
                IllegalStateException.class,
                () -> item.recordValidation(List.of())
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
}
