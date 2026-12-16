package dev.abacaxi.siscomexintegration.application.port.in;

/** Queries E-Docex document metadata. */
public interface EDocexUseCase {
    String getDocumentTypesByOperation(String operationType);
    String getDocumentTypeKeywords(String documentTypeId);
}
