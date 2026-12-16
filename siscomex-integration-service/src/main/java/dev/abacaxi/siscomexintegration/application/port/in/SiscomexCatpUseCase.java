package dev.abacaxi.siscomexintegration.application.port.in;

import java.util.Map;

/**
 * Application use cases for read-only Siscomex CATP operations.
 */
public interface SiscomexCatpUseCase {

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
