package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.UUID;

import dev.abacaxi.siscomexintegration.application.exception.CustomsDeclarationNotFoundException;
import dev.abacaxi.siscomexintegration.application.port.in.ConsultCustomsDeclarationUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpItemsModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.in.GetDuimpRegistrationModelUseCase;
import dev.abacaxi.siscomexintegration.application.port.out.SiscomexDuimpPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;

@RestController
@RequestMapping("/api/customs-declarations")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CustomsDeclarationConsultationController {

    private final ConsultCustomsDeclarationUseCase consultCustomsDeclaration;
    private final GetDuimpModelUseCase getDuimpModel;
    private final GetDuimpItemsModelUseCase getDuimpItemsModel;
    private final GetDuimpRegistrationModelUseCase getDuimpRegistrationModel;
    private final SiscomexDuimpPort siscomexDuimpPort;

    public CustomsDeclarationConsultationController(
            ConsultCustomsDeclarationUseCase consultCustomsDeclaration,
            GetDuimpModelUseCase getDuimpModel,
            GetDuimpItemsModelUseCase getDuimpItemsModel,
            GetDuimpRegistrationModelUseCase getDuimpRegistrationModel,
            SiscomexDuimpPort siscomexDuimpPort
    ) {
        this.consultCustomsDeclaration = consultCustomsDeclaration;
        this.getDuimpModel = getDuimpModel;
        this.getDuimpItemsModel = getDuimpItemsModel;
        this.getDuimpRegistrationModel = getDuimpRegistrationModel;
        this.siscomexDuimpPort = siscomexDuimpPort;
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

    @GetMapping("/siscomex/model")
    public ResponseEntity<String> getModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        String response = getDuimpModel.getModel(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @GetMapping("/siscomex/model/items")
    public ResponseEntity<String> getItemsModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        String response = getDuimpItemsModel.getModel(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @GetMapping("/siscomex/model/registration")
    public ResponseEntity<String> getRegistrationModel(
            @RequestParam String number,
            @RequestParam String version
    ) {
        String response = getDuimpRegistrationModel.getModel(number, version);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @PostMapping("/siscomex/{number}/{version}/diagnostics")
    public ResponseEntity<String> requestDiagnostic(
            @PathVariable String number,
            @PathVariable String version
    ) {
        String response = siscomexDuimpPort.requestDiagnostic(number, version);

        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @GetMapping("/siscomex/{number}/{version}/diagnostics")
    public ResponseEntity<String> getDianostic(
            @PathVariable String number,
            @PathVariable String version
    ) {
        String response = siscomexDuimpPort.getDiagnostic(number, version);

        return ResponseEntity.accepted()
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
        MediaType contentType = exception.getResponseHeaders() != null
                ? exception.getResponseHeaders().getContentType()
                : null;

        return ResponseEntity.status(exception.getStatusCode())
                .contentType(contentType != null ? contentType : MediaType.TEXT_PLAIN)
                .body(exception.getResponseBodyAsString());
    }
}
