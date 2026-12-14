package dev.abacaxi.siscomexintegration.infrastructure.persistence.adapter;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.json.JsonMapper;

import dev.abacaxi.siscomexintegration.application.event.CustomsDeclarationStatusChanged;
import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationEventPublisher;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.OutboxEventEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataOutboxEventRepository;

@Repository
public class OutboxCustomsDeclarationEventPublisher
        implements CustomsDeclarationEventPublisher {

    private final SpringDataOutboxEventRepository repository;
    private final JsonMapper jsonMapper;
    private final String topic;

    public OutboxCustomsDeclarationEventPublisher(
            SpringDataOutboxEventRepository repository,
            JsonMapper jsonMapper,
            @Value("${customs.events.topic}") String topic
    ) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @Override
    public void publish(CustomsDeclarationStatusChanged event) {
        try {
            String payload = jsonMapper.writeValueAsString(event);

            repository.save(new OutboxEventEntity(
                    event.eventId(),
                    event.declarationId(),
                    topic,
                    event.declarationId().toString(),
                    payload,
                    Instant.now()
            ));
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not persist customs declaration event",
                    exception
            );
        }
    }

}
