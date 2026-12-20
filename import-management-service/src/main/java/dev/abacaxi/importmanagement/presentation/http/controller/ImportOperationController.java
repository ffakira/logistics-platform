package dev.abacaxi.importmanagement.presentation.http.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.abacaxi.importmanagement.application.service.ImportOperationService;
import dev.abacaxi.importmanagement.presentation.http.dto.request.AssociateDuimpRequest;
import dev.abacaxi.importmanagement.presentation.http.dto.request.CreateImportOperationRequest;
import dev.abacaxi.importmanagement.presentation.http.dto.response.ImportOperationResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/import-operations")
public class ImportOperationController {

    private final ImportOperationService service;

    public ImportOperationController(ImportOperationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ImportOperationResponse> create(
            @Valid @RequestBody CreateImportOperationRequest request
    ) {
        ImportOperationResponse response = ImportOperationResponse.from(
                service.create(request.mode(), request.declarationNumber())
        );

        return ResponseEntity.created(
                URI.create("/api/import-operations/" + response.id())
        ).body(response);
    }

    @GetMapping("/{operationId}")
    public ResponseEntity<ImportOperationResponse> get(
            @PathVariable UUID operationId
    ) {
        return ResponseEntity.ok(
                ImportOperationResponse.from(service.get(operationId))
        );
    }

    @PostMapping("/{operationId}/duimp")
    public ResponseEntity<ImportOperationResponse> associateDuimp(
            @PathVariable UUID operationId,
            @Valid @RequestBody AssociateDuimpRequest request
    ) {
        return ResponseEntity.ok(
                ImportOperationResponse.from(
                        service.associateDuimp(
                                operationId,
                                request.declarationNumber()
                        )
                )
        );
    }
}
