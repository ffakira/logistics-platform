package dev.abacaxi.siscomexintegration.presentation.http.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.port.in.ReceiveSiscomexWebhookNotificationUseCase;
import dev.abacaxi.siscomexintegration.infrastructure.siscomex.configuration.SiscomexWebhookProperties;

@RestController
@RequestMapping("/api/webhooks/siscomex")
public class SiscomexDuimpWebhookController {

    private static final String EXPECTED_EVENT_TYPE = "dimp-situacao-import";

    private final ReceiveSiscomexWebhookNotificationUseCase receiveNotification;
    private final SiscomexWebhookProperties properties;
    private final JsonMapper jsonMapper;

    public SiscomexDuimpWebhookController(
            ReceiveSiscomexWebhookNotificationUseCase receiveNotification,
            SiscomexWebhookProperties properties,
            JsonMapper jsonMapper
    ) {
        this.receiveNotification = receiveNotification;
        this.properties = properties;
        this.jsonMapper = jsonMapper;
    }

    @PostMapping("/duimp")
    public ResponseEntity<String> receive(
            @RequestHeader(name = "event-type", required = false)
            String eventType,

            @RequestHeader(name = "secret", required = false)
            String secret,

            @RequestBody
            String payload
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

        try {
            if (!jsonMapper.readTree(payload).isObject()) {
                return ResponseEntity.badRequest()
                        .body("Webhook payload must be a JSON object");
            }
        } catch (Exception exception) {
            return ResponseEntity.badRequest()
                    .body("Invalid JSON payload");
        }

        boolean accepted = receiveNotification.receive(eventType, payload);

        return ResponseEntity.accepted()
                .body(accepted ? "QUEUED" : "DUPLICATE");
    }

    private boolean isValidSecret(String suppliedSecret) {
        if (!StringUtils.hasText(suppliedSecret)) {
            return false;
        }

        byte[] expected = properties.secret().getBytes(StandardCharsets.UTF_8);
        byte[] supplied = suppliedSecret.getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expected, supplied);
    }
}
