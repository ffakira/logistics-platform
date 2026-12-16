package dev.abacaxi.siscomexintegration.infrastructure.siscomex.catp.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * HTTP client for Siscomex CATP read and export operations.
 *
 * Authentication is provided by the shared authenticated RestClient.
 */
@Component
public class SiscomexCatpClient {

    private static final String PRODUCTS_PATH =
            "/catp/api/ext/produto";

    private static final String PRODUCT_VERSION_PATH =
            PRODUCTS_PATH + "/{cpfCnpjRaiz}/{codigo}/{versao}";

    private static final String PRODUCT_EXPORT_PATH =
            PRODUCTS_PATH + "/exportar/{cpfCnpjRaiz}/{exibirDesativados}";

    private static final String FOREIGN_OPERATORS_PATH =
            "/catp/api/ext/operador-estrangeiro";

    private static final String FOREIGN_OPERATOR_VERSION_PATH =
            FOREIGN_OPERATORS_PATH
                    + "/{cpfCnpjRaiz}/{codigoPais}/{codigo}/{versao}";

    private static final String FOREIGN_OPERATOR_EXPORT_PATH =
            FOREIGN_OPERATORS_PATH
                    + "/exportar/{cpfCnpjRaiz}/{exibirDesativados}";

    private static final String MANUFACTURER_EXPORT_PATH =
            "/catp/api/ext/fabricante/exportar/{cpfCnpjRaiz}";

    private final RestClient restClient;

    public SiscomexCatpClient(
            @Qualifier("siscomexAuthenticatedRestClient")
            RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public String searchProducts(Map<String, String> queryParameters) {
        return getCollection(PRODUCTS_PATH, queryParameters);
    }

    public String getProductVersion(
            String cpfCnpjRaiz,
            String codigo,
            String versao
    ) {
        return restClient.get()
                .uri(PRODUCT_VERSION_PATH, cpfCnpjRaiz, codigo, versao)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public byte[] exportProducts(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return getExport(
                PRODUCT_EXPORT_PATH,
                cpfCnpjRaiz,
                exibirDesativados
        );
    }

    public String searchForeignOperators(
            Map<String, String> queryParameters
    ) {
        return getCollection(
                FOREIGN_OPERATORS_PATH,
                queryParameters
        );
    }

    public String getForeignOperatorVersion(
            String cpfCnpjRaiz,
            String codigoPais,
            String codigo,
            String versao
    ) {
        return restClient.get()
                .uri(
                        FOREIGN_OPERATOR_VERSION_PATH,
                        cpfCnpjRaiz,
                        codigoPais,
                        codigo,
                        versao
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    public byte[] exportForeignOperators(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return getExport(
                FOREIGN_OPERATOR_EXPORT_PATH,
                cpfCnpjRaiz,
                exibirDesativados
        );
    }

    public byte[] exportManufacturerAssociations(String cpfCnpjRaiz) {
        return restClient.get()
                .uri(MANUFACTURER_EXPORT_PATH, cpfCnpjRaiz)
                .accept(MediaType.ALL)
                .retrieve()
                .body(byte[].class);
    }

    private byte[] getExport(
            String path,
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return restClient.get()
                .uri(path, cpfCnpjRaiz, exibirDesativados)
                .accept(MediaType.ALL)
                .retrieve()
                .body(byte[].class);
    }

    private String getCollection(
            String path,
            Map<String, String> queryParameters
    ) {
        return restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path(path);

                    queryParameters.forEach(
                            (name, value) -> builder.queryParam(name, value)
                    );

                    return builder.build();
                })
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }
}
