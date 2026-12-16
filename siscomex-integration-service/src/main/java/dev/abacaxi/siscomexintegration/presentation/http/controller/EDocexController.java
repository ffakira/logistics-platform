package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import dev.abacaxi.siscomexintegration.application.port.in.EDocexUseCase;

/**
 * REST controller responsible for retrieving E-Docex document metadata.
 *
 * <p>Provides endpoints for querying document types associated with an operation
 * and retrieving the keywords supported by a specific document type.</p>
 *
 * <p>All endpoints require an authenticated user. Requests are delegated to
 * {@link EDocexUseCase}, keeping integration logic outside the presentation layer.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class EDocexController {

    private final EDocexUseCase edocex;

    /**
     * Creates the controller with the application use case for E-Docex queries.
     *
     * @param edocex use case responsible for retrieving E-Docex document metadata
     */
    public EDocexController(EDocexUseCase edocex) {
        this.edocex = edocex;
    }

    /**
     * Retrieves the document types available for a given operation type.
     *
     * @param operationType identifier of the operation type
     * @return the supported document types as a JSON response
     */
    @GetMapping("/siscomex/edocex/operations/{operationType}/document-types")
    public ResponseEntity<String> getDocumentTypesByOperation(
            @PathVariable String operationType
    ) {
        return json(edocex.getDocumentTypesByOperation(operationType));
    }

    /**
     * Retrieves the keywords associated with a document type.
     *
     * @param documentTypeId identifier of the document type
     * @return the document type keywords as a JSON response
     */
    @GetMapping("/siscomex/edocex/document-types/{documentTypeId}/keywords")
    public ResponseEntity<String> getDocumentTypeKeywords(
            @PathVariable String documentTypeId
    ) {
        return json(edocex.getDocumentTypeKeywords(documentTypeId));
    }

    /**
     * Builds a successful JSON response.
     *
     * @param body response payload
     * @return HTTP 200 response with a JSON content type and the supplied body
     */
    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
