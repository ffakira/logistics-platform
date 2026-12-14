package dev.abacaxi.customservices.application.port.out;

import java.util.List;

public interface SiscomexCctPort {

    String consultStock(List<String> numbers);
}
