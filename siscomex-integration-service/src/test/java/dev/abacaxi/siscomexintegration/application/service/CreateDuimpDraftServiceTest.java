package dev.abacaxi.siscomexintegration.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CreateDuimpDraftServiceTest {

    private SiscomexDuimpPort siscomexDuimpPort;
    private CreateDuimpDraftService service;

    @BeforeEach
    void setUp() {
        siscomexDuimpPort = mock(SiscomexDuimpPort.class);
        service = new CreateDuimpDraftService(siscomexDuimpPort);
    }

    @Test
    void shouldCreateDuimpDraft() {
        String requestBody = """
                {"identificacao":{},"carga":{},"documentos":{}}
                """;

        String expectedResponse = """
                {"identificacao":{"numero":"26BR0000042148","versao":"0000"}}
                """;

        when(siscomexDuimpPort.createDuimpDraft(requestBody))
                .thenReturn(expectedResponse);

        String response = service.create(requestBody);

        assertEquals(expectedResponse, response);
        verify(siscomexDuimpPort).createDuimpDraft(requestBody);
    }

    @Test
    void shouldRejectNullRequestBody() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.create(null)
        );
    }

    @Test
    void shouldRejectBlankRequestBody() {
        assertThrows(
                InvalidRequestException.class,
                () -> service.create("  ")
        );
    }
}
