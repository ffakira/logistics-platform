package dev.abacaxi.customservices.presentation.http.controller;

import dev.abacaxi.customservices.application.port.in.RegisterCustomsDeclarationUseCase;
import dev.abacaxi.customservices.domain.model.CustomsDeclaration;
import dev.abacaxi.customservices.presentation.http.dto.request.RegisterCustomsDeclarationRequest;
import dev.abacaxi.customservices.presentation.http.dto.response.CustomsDeclarationResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customs-declarations")
public class CustomsDeclarationController {

    private final RegisterCustomsDeclarationUseCase registerCustomsDeclaration;

    public CustomsDeclarationController(
            RegisterCustomsDeclarationUseCase registerCustomsDeclaration
    ) {
        this.registerCustomsDeclaration = registerCustomsDeclaration;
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

}
