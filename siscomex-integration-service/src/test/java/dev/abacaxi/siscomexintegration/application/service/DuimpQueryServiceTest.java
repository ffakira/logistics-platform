package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DuimpQueryServiceTest {

    private final DuimpQueryService service = new DuimpQueryService(null);

    @Test
    void shouldRejectBlankDeclarationNumber() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.findRegisteredDuimp(" ", "1")
        );
    }

    @Test
    void shouldRejectBlankDeclarationVersion() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.findRegisteredDuimp("123", "")
        );
    }

    @Test
    void shouldRejectInvalidInitialItem() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.getItems("123", "1", 0, 10)
        );
    }

    @Test
    void shouldRejectInvalidPageSize() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.getItems("123", "1", 1, 0)
        );
    }

    @Test
    void shouldRejectBlankItemNumber() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.getItem("123", "1", " ")
        );
    }
}
