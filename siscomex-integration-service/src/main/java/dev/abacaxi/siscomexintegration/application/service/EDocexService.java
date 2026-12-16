package dev.abacaxi.siscomexintegration.application.service;

import dev.abacaxi.siscomexintegration.application.exception.InvalidRequestException;
import dev.abacaxi.siscomexintegration.application.port.in.EDocexUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;

/**
 * Application service responsible for retrieving E-Docex metadata.
 *
 * <p>Validates query parameters before delegating metadata requests to the
 * Siscomex integration port.</p>
 */
public class EDocexService implements EDocexUseCase {

    private final SiscomexDuimpPort port;

    /**
     * Creates a service for retrieving E-Docex metadata.
     *
     * @param port port used to communicate with Siscomex
     */
    public EDocexService(SiscomexDuimpPort port) {
        this.port = port;
    }

    /**
     * Retrieves document types available for a given operation type.
     *
     * @param operationType operation type used to filter document types
     * @return document types returned by Siscomex
     * @throws InvalidRequestException if the operation type is null or blank
     */
    @Override
    public String getDocumentTypesByOperation(String operationType) {
        requireText(operationType, "Operation type");
        return port.getDocumentTypesByOperation(operationType);
    }

    /**
     * Retrieves keywords associated with a document type.
     *
     * @param documentTypeId document type identifier
     * @return document type keywords returned by Siscomex
     * @throws InvalidRequestException if the document type ID is null or blank
     */
    @Override
    public String getDocumentTypeKeywords(String documentTypeId) {
        requireText(documentTypeId, "Document type ID");
        return port.getDocumentTypeKeywords(documentTypeId);
    }

    /**
     * Validates that a required text parameter is present.
     *
     * @param value parameter value to validate
     * @param label parameter label used in the exception message
     * @throws InvalidRequestException if the value is null or blank
     */
    private void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(label + " is required");
        }
    }
}
