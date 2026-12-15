package dev.abacaxi.siscomexintegration.application.port.out;

import java.util.Map;

/**
 * Outbound port for read operations supported by the Siscomex CATP API.
 */
public interface SiscomexCatpPort {

    String searchProducts(Map<String, String> queryParameters);

    String getProductVersion(
            String cpfCnpjRaiz,
            String codigo,
            String versao
    );

    String exportProducts(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    );

    String searchForeignOperators(Map<String, String> queryParameters);

    String getForeignOperatorVersion(
            String cpfCnpjRaiz,
            String codigoPais,
            String codigo,
            String versao
    );

    String exportForeignOperators(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    );

    String exportManufacturerAssociations(String cpfCnpjRaiz);
}
