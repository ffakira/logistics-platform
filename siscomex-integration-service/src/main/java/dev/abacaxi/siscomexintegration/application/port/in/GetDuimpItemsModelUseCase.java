package dev.abacaxi.siscomexintegration.application.port.in;

public interface GetDuimpItemsModelUseCase {

    String getModel(
            String declarationNumber,
            String version,
            int initialItem,
            int pageSize
    );
}
