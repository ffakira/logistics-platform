package dev.abacaxi.siscomexintegration.application.port.in;

/** Read operations for an existing DUIMP and its calculated data. */
public interface DuimpQueryUseCase {
    String findRegisteredDuimp(String number, String version);
    String getCalculatedValues(String number, String version);
    String getItems(String number, String version, int initialItem, int pageSize);
    String getItem(String number, String version, String itemNumber);
    String getCalculatedItemValues(String number, String version, String itemNumber);
}
