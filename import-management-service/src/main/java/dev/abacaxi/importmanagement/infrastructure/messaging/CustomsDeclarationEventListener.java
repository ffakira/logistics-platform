package dev.abacaxi.importmanagement.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.importmanagement.application.event.CustomsDeclarationStatusChanged;
import dev.abacaxi.importmanagement.application.service.ProcessCustomsDeclarationStatusChangedService;

@Component
public class CustomsDeclarationEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(CustomsDeclarationEventListener.class);

    private final JsonMapper jsonMapper;
    private final ProcessCustomsDeclarationStatusChangedService service;

    public CustomsDeclarationEventListener(
            JsonMapper jsonMapper,
            ProcessCustomsDeclarationStatusChangedService service
    ) {
        this.jsonMapper = jsonMapper;
        this.service = service;
    }

    @KafkaListener(
        topics = "${customs.events.topic:customs.declaration.status-changed}",
        groupId = "${spring.kafka.consumer.group-id:import-management-service}"
    )
    public void consume(String payload) throws JacksonException {
        CustomsDeclarationStatusChanged event = jsonMapper.readValue(
                payload,
                CustomsDeclarationStatusChanged.class
        );

        int updatedShipments = service.execute(event);

        log.info(
                "Processed customs declaration event {} for declaration {}. Updated shipments: {}",
                event.eventId(),
                event.declarationId(),
                updatedShipments
        );
    }
}
