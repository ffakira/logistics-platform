package dev.abacaxi.siscomexintegration.application.service;

import java.util.List;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCctStockUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexCctPort;

public class ConsultCctStockService implements ConsultCctStockUseCase {

    private static final int MAX_NUMBERS = 50;

    private final SiscomexCctPort siscomexCctPort;

    public ConsultCctStockService(SiscomexCctPort siscomexCctPort) {
        this.siscomexCctPort = siscomexCctPort;
    }

    @Override
    public String consult(List<String> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one DUIMP or CE Mercante number is required"
            );
        }

        if (numbers.size() > MAX_NUMBERS) {
            throw new IllegalArgumentException(
                    "A maximum of 50 DUIMP or CE Mercante numbers is allowed"
            );
        }

        List<String> normalizedNumbers = numbers.stream()
                .map(number -> {
                    if (number == null || number.isBlank()) {
                        throw new IllegalArgumentException(
                                "DUIMP or CE Mercante numbers cannot be blank"
                        );
                    }

                    return number.trim();
                })
                .toList();

        return siscomexCctPort.consultStock(normalizedNumbers);
    }
}
