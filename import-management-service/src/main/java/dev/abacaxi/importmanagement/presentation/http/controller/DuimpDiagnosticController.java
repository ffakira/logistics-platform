package dev.abacaxi.importmanagement.presentation.http.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.abacaxi.importmanagement.application.service.DuimpDiagnosticService;

@RestController
@RequestMapping(
        "/api/import-operations/{operationId}/duimp/{number}/{version}/diagnostics"
)
public class DuimpDiagnosticController {

    private final DuimpDiagnosticService diagnostics;

    public DuimpDiagnosticController(DuimpDiagnosticService diagnostics) {
        this.diagnostics = diagnostics;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> request(
            @PathVariable UUID operationId,
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(diagnostics.request(
                        operationId,
                        number,
                        version,
                        body
                ));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> get(
            @PathVariable UUID operationId,
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(diagnostics.get(operationId, number, version));
    }

    @PostMapping(
            value = "/unlock",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> unlock(
            @PathVariable UUID operationId,
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(diagnostics.unlock(
                operationId,
                number,
                version
        ));
    }

    private ResponseEntity<String> json(String body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
