package dev.abacaxi.customservices.infrastructure.siscomex.cct.aquaviary.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import dev.abacaxi.customservices.application.port.out.SiscomexCctPort;
import dev.abacaxi.customservices.infrastructure.siscomex.cct.aquaviary.client.SiscomexCctClient;

@Component
public class SiscomexCctAdapter implements SiscomexCctPort {

    private final SiscomexCctClient client;

    public SiscomexCctAdapter(SiscomexCctClient client) {
        this.client = client;
    }

    @Override
    public String consultStock(List<String> numbers) {
        return client.consultStock(numbers);
    }
}
