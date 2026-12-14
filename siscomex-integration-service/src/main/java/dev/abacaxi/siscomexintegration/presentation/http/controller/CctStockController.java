package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.util.List;

import dev.abacaxi.siscomexintegration.application.port.in.ConsultCctStockUseCase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;

@RestController
@RequestMapping("/api/cct/aquaviary")
@PreAuthorize("@serviceAuthorization.isUser(authentication)")
public class CctStockController {

    private final ConsultCctStockUseCase consultCctStock;

    public CctStockController(ConsultCctStockUseCase consultCctStock) {
        this.consultCctStock = consultCctStock;
    }

    @GetMapping("/stock")
    public ResponseEntity<String> consultStock(
            @RequestParam("numeros") List<String> numbers
    ) {
        String response = consultCctStock.consult(numbers);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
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
                .contentType(contentType != null
                        ? contentType
                        : MediaType.APPLICATION_JSON)
                .body(exception.getResponseBodyAsString());
    }
}
