package dev.abacaxi.siscomexintegration.application.service;

import java.util.Map;

import dev.abacaxi.siscomexintegration.application.port.in.SiscomexCatpUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCatpPort;

/**
 * Coordinates CATP operations through the outbound port.
 */
public class SiscomexCatpService implements SiscomexCatpUseCase {

    private final SiscomexCatpPort siscomexCatpPort;

    public SiscomexCatpService(SiscomexCatpPort siscomexCatpPort) {
        this.siscomexCatpPort = siscomexCatpPort;
    }

    @Override
    public String searchProducts(Map<String, String> queryParameters) {
        return siscomexCatpPort.searchProducts(queryParameters);
    }

    @Override
    public String getProductVersion(
            String cpfCnpjRaiz,
            String codigo,
            String versao
    ) {
        return siscomexCatpPort.getProductVersion(
                cpfCnpjRaiz,
                codigo,
                versao
        );
    }

    @Override
    public String exportProducts(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return siscomexCatpPort.exportProducts(
                cpfCnpjRaiz,
                exibirDesativados
        );
    }

    @Override
    public String searchForeignOperators(
            Map<String, String> queryParameters
    ) {
        return siscomexCatpPort.searchForeignOperators(queryParameters);
    }

    @Override
    public String getForeignOperatorVersion(
            String cpfCnpjRaiz,
            String codigoPais,
            String codigo,
            String versao
    ) {
        return siscomexCatpPort.getForeignOperatorVersion(
                cpfCnpjRaiz,
                codigoPais,
                codigo,
                versao
        );
    }

    @Override
    public String exportForeignOperators(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return siscomexCatpPort.exportForeignOperators(
                cpfCnpjRaiz,
                exibirDesativados
        );
    }

    @Override
    public String exportManufacturerAssociations(String cpfCnpjRaiz) {
        return siscomexCatpPort.exportManufacturerAssociations(cpfCnpjRaiz);
    }
}
