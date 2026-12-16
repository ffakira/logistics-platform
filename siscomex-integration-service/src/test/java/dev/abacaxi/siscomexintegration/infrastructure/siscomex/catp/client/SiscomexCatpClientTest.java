package dev.abacaxi.siscomexintegration.infrastructure.siscomex.catp.client;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import org.springframework.web.client.RestClient;

class SiscomexCatpClientTest {

    private static final String BASE_URL =
            "https://val.portalunico.siscomex.gov.br";

    private static final String ROOT = "00055555";

    private static final byte[] EXPECTED_ZIP = {
            0x50, 0x4B, 0x03, 0x04,
            0x00, 0x00, 0x00, 0x00
    };

    private MockRestServiceServer server;
    private SiscomexCatpClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE_URL);

        server = MockRestServiceServer.bindTo(builder).build();

        client = new SiscomexCatpClient(builder.build());
    }

    @Test
    void shouldSearchProducts() {
        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("cpfCnpjRaiz", ROOT);
        parameters.put("codigo", "PRODUCT-001");

        String expectedBody = """
                {"produtos":[]}
                """;

        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/produto"
                                + "?cpfCnpjRaiz=" + ROOT
                                + "&codigo=PRODUCT-001"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        expectedBody,
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(expectedBody, client.searchProducts(parameters));

        server.verify();
    }

    @Test
    void shouldGetProductVersion() {
        String expectedBody = """
                {"codigo":"PRODUCT-001","versao":"0001"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/produto/"
                                + ROOT + "/PRODUCT-001/0001"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        expectedBody,
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(
                expectedBody,
                client.getProductVersion(ROOT, "PRODUCT-001", "0001")
        );

        server.verify();
    }

    @Test
    void shouldExportProductsAsZipBytes() {
        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/produto/exportar/"
                                + ROOT + "/false"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.ACCEPT, "*/*"))
                .andRespond(withSuccess(
                        EXPECTED_ZIP,
                        MediaType.APPLICATION_OCTET_STREAM
                ));

        assertArrayEquals(
                EXPECTED_ZIP,
                client.exportProducts(ROOT, false)
        );

        server.verify();
    }

    @Test
    void shouldSearchForeignOperators() {
        Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("cpfCnpjRaiz", ROOT);

        String expectedBody = """
                {"operadoresEstrangeiros":[]}
                """;

        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/operador-estrangeiro"
                                + "?cpfCnpjRaiz=" + ROOT
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        expectedBody,
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(
                expectedBody,
                client.searchForeignOperators(parameters)
        );

        server.verify();
    }

    @Test
    void shouldGetForeignOperatorVersion() {
        String expectedBody = """
                {"codigo":"OPERATOR-001","versao":"0001"}
                """;

        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/operador-estrangeiro/"
                                + ROOT + "/US/OPERATOR-001/0001"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        expectedBody,
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(
                expectedBody,
                client.getForeignOperatorVersion(
                        ROOT,
                        "US",
                        "OPERATOR-001",
                        "0001"
                )
        );

        server.verify();
    }

    @Test
    void shouldExportForeignOperatorsAsZipBytes() {
        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/operador-estrangeiro/"
                                + "exportar/" + ROOT + "/true"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.ACCEPT, "*/*"))
                .andRespond(withSuccess(
                        EXPECTED_ZIP,
                        MediaType.APPLICATION_OCTET_STREAM
                ));

        assertArrayEquals(
                EXPECTED_ZIP,
                client.exportForeignOperators(ROOT, true)
        );

        server.verify();
    }

    @Test
    void shouldExportManufacturerAssociationsAsZipBytes() {
        server.expect(requestTo(
                        BASE_URL + "/catp/api/ext/fabricante/exportar/"
                                + ROOT
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.ACCEPT, "*/*"))
                .andRespond(withSuccess(
                        EXPECTED_ZIP,
                        MediaType.APPLICATION_OCTET_STREAM
                ));

        assertArrayEquals(
                EXPECTED_ZIP,
                client.exportManufacturerAssociations(ROOT)
        );

        server.verify();
    }
}
