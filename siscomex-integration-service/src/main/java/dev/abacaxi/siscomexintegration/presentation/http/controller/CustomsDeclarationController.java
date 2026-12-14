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

@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CustomsDeclarationController {

    private final RegisterCustomsDeclarationUseCase registerCustomsDeclaration;
    private final CustomsDeclarationRepository customsDeclarationRepository;

    public CustomsDeclarationController(
            RegisterCustomsDeclarationUseCase registerCustomsDeclaration,
            CustomsDeclarationRepository customsDeclarationRepository
    ) {
        this.registerCustomsDeclaration = registerCustomsDeclaration;
        this.customsDeclarationRepository = customsDeclarationRepository;
    }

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
