package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import dev.abacaxi.siscomexintegration.application.port.in.CreateDuimpRectificationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.RequestDuimpRegistrationUseCase;

/**
 * REST controller responsible for DUIMP rectification and registration operations.
 *
 * <p>All endpoints require an authenticated user. Rectification and registration
 * requests are delegated to their respective application use cases, keeping
 * lifecycle orchestration and Siscomex communication outside the presentation layer.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class DuimpRegistrationController {

    private final CreateDuimpRectificationUseCase rectification;
    private final RequestDuimpRegistrationUseCase registration;

    /**
     * Creates the controller with the application use cases required to manage
     * DUIMP rectification and registration.
     *
     * @param rectification use case responsible for creating a DUIMP rectification
     * @param registration use case responsible for requesting DUIMP registration
     */
    public DuimpRegistrationController(
            CreateDuimpRectificationUseCase rectification,
            RequestDuimpRegistrationUseCase registration
    ) {
        this.rectification = rectification;
        this.registration = registration;
    }

    /**
     * Creates a rectification request for an existing DUIMP.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version to rectify
     * @param body JSON payload containing the rectification data
     * @return the rectification result as a JSON response with HTTP status {@code 200 OK}
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> createRectification(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return json(rectification.create(number, version, body));
    }

    /**
     * Submits a registration request for a DUIMP.
     *
     * @param number DUIMP identification number
     * @param version DUIMP version to register
     * @param body JSON payload containing the registration request data
     * @return the registration result with HTTP status {@code 202 Accepted}
     */
    @PostMapping(
            value = "/siscomex/{number}/{version}/registration",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> requestRegistration(
            @PathVariable String number,
            @PathVariable String version,
            @RequestBody String body
    ) {
        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(registration.request(number, version, body));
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
