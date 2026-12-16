package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.port.in.EDocexUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/** Application service for E-Docex metadata queries. */
public class EDocexService implements EDocexUseCase {
    private final SiscomexDuimpPort port;

    public EDocexService(SiscomexDuimpPort port) {
        this.port = port;
    }

    @Override
    public String getDocumentTypesByOperation(String operationType) {
        requireText(operationType, "Operation type");
        return port.getDocumentTypesByOperation(operationType);
    }

    @Override
    public String getDocumentTypeKeywords(String documentTypeId) {
        requireText(documentTypeId, "Document type ID");
        return port.getDocumentTypeKeywords(documentTypeId);
    }

    private void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
    }
}
