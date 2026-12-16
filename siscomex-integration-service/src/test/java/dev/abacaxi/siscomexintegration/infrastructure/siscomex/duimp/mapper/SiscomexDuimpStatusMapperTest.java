package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationStatus;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class SiscomexDuimpStatusMapperTest {

    private SiscomexDuimpStatusMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new SiscomexDuimpStatusMapper(JsonMapper.builder().build());
    }

    @Test
    void shouldMapRecognisedStatusFromResponse() {
        String response = """
                {
                    "situacao": {
                        "situacaoDuimp": "REGISTRADA_AGUARDANDO_CANAL"
                    }
                }
                """;

        assertEquals(
                DeclarationStatus.PROCESSING,
                mapper.mapResponse(response).orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownStatus() {
        String response = """
                {
                    "situacao": {
                        "situacaoDuimp": "UNKNOWN_STATUS"
                    }
                }
                """;

        assertFalse(mapper.mapResponse(response).isPresent());
    }

    @Test
    void shouldReturnEmptyWhenStatusIsMissing() {
        String response = """
                {
                    "situacao": {}
                }
                """;

        assertFalse(mapper.mapResponse(response).isPresent());
    }

    @Test
    void shouldReturnEmptyWhenSituationIsMissing() {
        assertFalse(mapper.mapResponse("{}").isPresent());
    }

    @Test
    void shouldPropagateMalformedJsonException() {
        assertThrows(
                JacksonException.class,
                () -> mapper.mapResponse("{ invalid json")
        );
    }

    @Test
    void shouldReturnEmptyWhenStatusIsNull() {
        String response = """
                {
                    "situacao": {
                        "situacaoDuimp": null
                    }
                }
                """;

        assertFalse(mapper.mapResponse(response).isPresent());
    }
}
