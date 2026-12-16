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

    byte[] exportProducts(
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

    byte[] exportForeignOperators(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    );

    byte[] exportManufacturerAssociations(String cpfCnpjRaiz);
}
