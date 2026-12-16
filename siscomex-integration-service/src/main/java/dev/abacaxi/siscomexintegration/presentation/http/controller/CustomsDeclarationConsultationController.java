package dev.abacaxi.siscomexintegration.presentation.http.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;

/**
 * REST controller responsible for consulting internal customs declaration data.
 *
 * <p>All endpoints in this controller are restricted to authenticated users.
 * Consultation is delegated to {@link ConsultCustomsDeclarationUseCase}, keeping
 * application logic outside the HTTP presentation layer.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CustomsDeclarationConsultationController {

    private final ConsultCustomsDeclarationUseCase consult;

    /**
     * Creates the controller with the customs declaration consultation use case.
     *
     * @param consult use case responsible for retrieving customs declaration data
     */
    public CustomsDeclarationConsultationController(ConsultCustomsDeclarationUseCase consult) {
        this.consult = consult;
    }

    /**
     * Consults a customs declaration using its identifier and version.
     *
     * @param id      unique identifier of the customs declaration
     * @param version declaration version to consult
     * @return the consultation result as a JSON response
     */
    @GetMapping("/{id}/consult")
    public ResponseEntity<String> consult(
            @PathVariable UUID id,
            @RequestParam String version
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(consult.consult(id, version));
    }
}
