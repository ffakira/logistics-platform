package dev.abacaxi.siscomexintegration.infrastructure.siscomex.catp.adapter;

import java.util.Map;

import org.springframework.stereotype.Component;

import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCatpPort;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.catp.client.SiscomexCatpClient;

@Component
public class SiscomexCatpAdapter implements SiscomexCatpPort {

    private final SiscomexCatpClient client;

    public SiscomexCatpAdapter(SiscomexCatpClient client) {
        this.client = client;
    }

    @Override
    public String searchProducts(Map<String, String> queryParameters) {
        return client.searchProducts(queryParameters);
    }

    @Override
    public String getProductVersion(
            String cpfCnpjRaiz,
            String codigo,
            String versao
    ) {
        return client.getProductVersion(cpfCnpjRaiz, codigo, versao);
    }

    @Override
    public String exportProducts(
            String cpfCnpjRaiz,
            boolean exibirDesativados
    ) {
        return client.exportProducts(cpfCnpjRaiz, exibirDesativados);
    }

    @Override
    public String searchForeignOperators(
            Map<String, String> queryParameters
    ) {
        return client.searchForeignOperators(queryParameters);
    }

    @Override
    public String getForeignOperatorVersion(
            String cpfCnpjRaiz,
            String codigoPais,
            String codigo,
            String versao
    ) {
        return client.getForeignOperatorVersion(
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
        return client.exportForeignOperators(
                cpfCnpjRaiz,
                exibirDesativados
        );
    }

    @Override
    public String exportManufacturerAssociations(String cpfCnpjRaiz) {
        return client.exportManufacturerAssociations(cpfCnpjRaiz);
    }
}
