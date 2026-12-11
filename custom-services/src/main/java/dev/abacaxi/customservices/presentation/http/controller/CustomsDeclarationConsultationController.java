package dev.abacaxi.customservices.presentation.http.controller;

import java.util.UUID;

import dev.abacaxi.customservices.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.customservices.application.port.in.ConsultCustomsDeclarationUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;

@RestController
@RequestMapping("/api/customs-declarations")
public class CustomsDeclarationConsultationController {

    private final ConsultCustomsDeclarationUseCase consultCustomsDeclaration;

    public CustomsDeclarationConsultationController(
            ConsultCustomsDeclarationUseCase consultCustomsDeclaration
    ) {
        this.consultCustomsDeclaration = consultCustomsDeclaration;
    }

    @GetMapping("/{id}/consult")
    public ResponseEntity<String> consult(
            @PathVariable UUID id,
            @RequestParam String version
    ) {
        String response = consultCustomsDeclaration.consult(id, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @ExceptionHandler(CustomsDeclarationNotFoundException.class)
    public ResponseEntity<String> handleNotFound(
            CustomsDeclarationNotFoundException exception
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<String> handleSiscomexError(
            HttpStatusCodeException exception
    ) {
        return ResponseEntity.status(exception.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(exception.getResponseBodyAsString());
    }

}
