package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dev.abacaxi.siscomexintegration.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.presentation.http.dto.request.RegisterCustomsDeclarationRequest;
import dev.abacaxi.siscomexintegration.presentation.http.dto.response.CustomsDeclarationResponse;
import jakarta.validation.Valid;

/**
 * REST controller responsible for registering and retrieving customs declarations.
 *
 * <p>All endpoints require an authenticated user. Reading an existing declaration
 * additionally requires the caller to have permission to access customs declaration
 * data.</p>
 *
 * <p>Registration is delegated to {@link RegisterCustomsDeclarationUseCase},
 * while retrieval uses {@link CustomsDeclarationRepository} to locate an existing
 * declaration.</p>
 */
@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CustomsDeclarationController {

    private final RegisterCustomsDeclarationUseCase registerCustomsDeclaration;
    private final CustomsDeclarationRepository customsDeclarationRepository;

    /**
     * Creates the controller with the dependencies required to register and retrieve
     * customs declarations.
     *
     * @param registerCustomsDeclaration use case responsible for registering declarations
     * @param customsDeclarationRepository repository used to retrieve declarations by identifier
     */
    public CustomsDeclarationController(
            RegisterCustomsDeclarationUseCase registerCustomsDeclaration,
            CustomsDeclarationRepository customsDeclarationRepository
    ) {
        this.registerCustomsDeclaration = registerCustomsDeclaration;
        this.customsDeclarationRepository = customsDeclarationRepository;
    }

    /**
     * Registers a customs declaration.
     *
     * @param request validated declaration registration details
     * @return the registered declaration with HTTP status {@code 201 Created}
     */
    @PostMapping
    public ResponseEntity<CustomsDeclarationResponse> register(
            @Valid @RequestBody RegisterCustomsDeclarationRequest request
    ) {
        CustomsDeclaration declaration = registerCustomsDeclaration.register(
                request.type(),
                request.declarationNumber()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CustomsDeclarationResponse.from(declaration));
    }

    /**
     * Retrieves a customs declaration by its unique identifier.
     *
     * <p>The caller must also satisfy the declaration-specific read authorization
     * requirement.</p>
     *
     * @param id unique identifier of the customs declaration
     * @return the requested customs declaration
     * @throws ResponseStatusException if no declaration exists for the supplied identifier,
     *                                  resulting in HTTP status {@code 404 Not Found}
     */
    @GetMapping("/{id}")
    @PreAuthorize("@serviceAuthorization.canReadCustomsDeclaration(authentication)")
    public CustomsDeclarationResponse findById(
            @PathVariable UUID id
    ) {
        return customsDeclarationRepository.findById(id)
                .map(CustomsDeclarationResponse::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customs declaration not found"
                ));
    }
}
