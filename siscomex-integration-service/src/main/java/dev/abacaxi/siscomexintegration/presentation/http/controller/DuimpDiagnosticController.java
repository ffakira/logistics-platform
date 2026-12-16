package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import dev.abacaxi.siscomexintegration.application.port.in.DuimpDiagnosticUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.UnlockDuimpDiagnosticUseCase;

/**
 * REST controller responsible for requesting, retrieving and unlocking DUIMP diagnostics.
 *
 * <p>All endpoints require an authenticated user. Diagnostic operations are delegated
 * to their respective application use cases, keeping Siscomex integration logic outside
 * the presentation layer.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class DuimpDiagnosticController {

    private final DuimpDiagnosticUseCase diagnostics;
    private final UnlockDuimpDiagnosticUseCase unlock;

    /**
     * Creates the controller with the use cases required to manage DUIMP diagnostics.
     *
     * @param diagnostics use case for requesting and retrieving diagnostic information
     * @param unlock use case for unlocking DUIMP diagnostics
     */
    public DuimpDiagnosticController(
            DuimpDiagnosticUseCase diagnostics,
            UnlockDuimpDiagnosticUseCase unlock
    ) {
        this.diagnostics = diagnostics;
        this.unlock = unlock;
    }

    /**
     * Submits a diagnostic request for a DUIMP.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @param body JSON payload containing the diagnostic request
     * @return the diagnostic request result with HTTP status {@code 202 Accepted}
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/diagnostics",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> request(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(diagnostics.request(number, version, body));
    }

    /**
     * Retrieves the diagnostic information for a DUIMP.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the diagnostic information as a JSON response
     */
    @GetMapping("/siscomex/{number}/{version}/diagnostics")
    public ResponseEntity<String> get(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(diagnostics.get(number, version));
    }

    /**
     * Unlocks diagnostics for a DUIMP.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version
     * @return the unlock operation result as a JSON response
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/diagnostics/unlock",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> unlock(
            @PathVariable String number,
            @PathVariable String version
    ) {
        return json(unlock.unlock(number, version));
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
