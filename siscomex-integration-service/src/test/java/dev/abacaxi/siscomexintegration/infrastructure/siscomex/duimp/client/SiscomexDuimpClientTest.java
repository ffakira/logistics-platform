package dev.abacaxi.siscomexintegration.infrastructure.siscomex.duimp.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import org.springframework.web.client.RestClient;

class SiscomexDuimpClientTest {

    private static final String BASE_URL =
            "https://val.portalunico.siscomex.gov.br";

    private static final String DUIMP_NUMBER = "21BR00000012345";
    private static final String VERSION = "0000";

    private MockRestServiceServer server;
    private SiscomexDuimpClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE_URL);

        server = MockRestServiceServer.bindTo(builder).build();

        client = new SiscomexDuimpClient(builder.build());
    }

    @Test
    void shouldFindRegisteredDuimp() {
        String expectedBody = """
                {"numero":"21BR00000012345","versao":"0000"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.findRegisteredDuimp(
                DUIMP_NUMBER,
                VERSION
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDuimpModel() {
        String expectedBody = """
                {"modelo":"duimp"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/modelo/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDuimpModel(
                DUIMP_NUMBER,
                VERSION
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDuimpItemsModel() {
        String expectedBody = """
                {"modelo":"itens"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/modelo/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION
                                + "/itens?inicial=1&tamanho=100"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDuimpItemsModel(
                DUIMP_NUMBER,
                VERSION,
                1,
                100
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDuimpRegistrationModel() {
        String expectedBody = """
                {"modelo":"registros"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/modelo/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION + "/registros"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDuimpRegistrationModel(
                DUIMP_NUMBER,
                VERSION
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRequestDiagnostics() {
        String requestBody = """
                {"tipo":"DIAGNOSTICO"}
                """;

        String expectedBody = """
                {"diagnosticos":[]}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION + "/diagnosticos"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(header(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(content().json(requestBody))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.requestDiagnostic(
                DUIMP_NUMBER,
                VERSION,
                requestBody
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDiagnostics() {
        String expectedBody = """
                {"diagnosticos":[]}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION + "/diagnosticos"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDiagnostic(
                DUIMP_NUMBER,
                VERSION
        );

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRequestRegistrationWithJsonBody() {
        String requestBody = """
                {
                    "totalItem": 0,
                    "confirmacaoAlertaErrosNaoImpeditivos": "NA"
                }
                """;

        String expectedResponse = """
                {"resultado":"recebido"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION + "/registros"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(header(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(content().json(requestBody))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedResponse));

        String response = client.requestRegistration(
                DUIMP_NUMBER,
                VERSION,
                requestBody
        );

        assertEquals(expectedResponse, response);
        server.verify();
    }

    @Test
    void shouldCreateDuimpDraft() {
        String requestBody = """
                {
                    "identificacao": {
                        "importador": {
                            "tipoImportador": "CNPJ",
                            "ni": "00055555000130"
                        }
                    },
                    "carga": {
                        "unidadeDeclarada": {
                            "codigo": "7912001"
                        }
                    },
                    "documentos": {
                        "documentosInstrucao": []
                    }
                }
                """;

        String expectedResponse = """
                {
                    "message": "DUIMP criada",
                    "identificacao": {
                        "numero": "21BR00000012345",
                        "versao": "0000"
                    }
                }
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(header(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(content().json(requestBody))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedResponse));

        String response = client.createDuimpDraft(requestBody);

        assertEquals(expectedResponse, response);
        server.verify();
    }

    @Test
    void shouldUpdateDuimpGeneralData() {
        String requestBody = """
                {"identificacao":{"versao":"0000"}}
                """;

        String expectedResponse = """
                {"resultado":"atualizado"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION
                ))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(header(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(content().json(requestBody))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedResponse));

        String response = client.updateDuimp(
                DUIMP_NUMBER,
                VERSION,
                requestBody
        );

        assertEquals(expectedResponse, response);
        server.verify();
    }

    @Test
    void shouldDeleteDuimpItem() {
        String itemNumber = "1";

        String expectedResponse = """
                {"resultado":"excluido"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/duimp-api/api/ext/duimp/"
                                + DUIMP_NUMBER + "/" + VERSION
                                + "/itens/" + itemNumber
                ))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedResponse));

        String response = client.deleteDuimpItem(
                DUIMP_NUMBER,
                VERSION,
                itemNumber
        );

        assertEquals(expectedResponse, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDocumentTypesByOperation() {
        String expectedBody = """
                {"tiposDocumento":[]}
                """;

        server.expect(requestTo(
                        BASE_URL
                                + "/edocex/api/ext/tipos-documentos-operacao/DUIMP"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDocumentTypesByOperation("DUIMP");

        assertEquals(expectedBody, response);
        server.verify();
    }

    @Test
    void shouldRetrieveDocumentTypeKeywords() {
        String documentTypeId = "49";

        String expectedBody = """
                {"palavrasChave":[]}
                """;

        server.expect(requestTo(
                        BASE_URL
                                + "/edocex/api/ext/tipos-documentos/"
                                + documentTypeId + "/palavras-chave"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Accept",
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andRespond(withStatus(HttpStatus.OK)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(expectedBody));

        String response = client.getDocumentTypeKeywords(documentTypeId);

        assertEquals(expectedBody, response);
        server.verify();
    }
}
