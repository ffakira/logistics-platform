package dev.abacaxi.customservices.presentation.http.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import dev.abacaxi.customservices.application.model.StatusNotificationResult;
import dev.abacaxi.customservices.application.port.in.ReceiveDuimpStatusNotificationUseCase;
import dev.abacaxi.customservices.domain.exception.InvalidDeclarationTransitionException;
import dev.abacaxi.customservices.infrastructure.siscomex.configuration.SiscomexWebhookProperties;
import dev.abacaxi.customservices.presentation.http.dto.request.DuimpStatusNotificationRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/siscomex")
public class SiscomexDuimpWebhookController {

    private static final String EXPECTED_EVENT_TYPE = "dimp-situacao-import";

    private final ReceiveDuimpStatusNotificationUseCase receiveNotification;
    private final SiscomexWebhookProperties properties;

    public SiscomexDuimpWebhookController(
            ReceiveDuimpStatusNotificationUseCase receiveNotification,
            SiscomexWebhookProperties properties
    ) {
        this.receiveNotification = receiveNotification;
        this.properties = properties;
    }

    @PostMapping("/duimp")
    public ResponseEntity<String> receive(
            @RequestHeader(name = "event-type", required = false)
            String eventType,

            @RequestHeader(name = "secret", required = false)
            String secret,

            @Valid @RequestBody
            DuimpStatusNotificationRequest request
    ) {
        if (!StringUtils.hasText(properties.secret())) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Webhook secret is not configured");
        }

        if (!isValidSecret(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid webhook secret");
        }

        if (!EXPECTED_EVENT_TYPE.equals(eventType)) {
            return ResponseEntity.badRequest()
                    .body("Unsupported Siscomex event type");
        }

        StatusNotificationResult result = receiveNotification.receive(
                request.identificacao().numero(),
                request.identificacao().versao(),
                request.situacaoDuimp(),
                request.dataEvento()
        );

        if (result == StatusNotificationResult.DECLARATION_NOT_FOUND) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(result.name());
        }

        return ResponseEntity.accepted().body(result.name());
    }

    private boolean isValidSecret(String suppliedSecret) {
        if (!StringUtils.hasText(suppliedSecret)) {
            return false;
        }

        byte[] expected = properties.secret().getBytes(StandardCharsets.UTF_8);
        byte[] supplied = suppliedSecret.getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expected, supplied);
    }

    @ExceptionHandler(InvalidDeclarationTransitionException.class)
    public ResponseEntity<String> handleInvalidTransition(
            InvalidDeclarationTransitionException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }

}
