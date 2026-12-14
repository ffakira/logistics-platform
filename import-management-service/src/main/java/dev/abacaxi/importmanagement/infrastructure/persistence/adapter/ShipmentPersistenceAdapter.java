package dev.abacaxi.importmanagement.infrastructure.persistence.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.port.ShipmentRepository;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.repository.SpringDataShipmentRepository;
import dev.abacaxi.importmanagement.infrastructure.persistence.mapper.ShipmentPersistenceMapper;

@Repository
public class ShipmentPersistenceAdapter implements ShipmentRepository {

    private final SpringDataShipmentRepository repository;
    private final ShipmentPersistenceMapper mapper;

    public ShipmentPersistenceAdapter(
            SpringDataShipmentRepository repository,
            ShipmentPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Shipment save(Shipment shipment) {
        ShipmentEntity entity = repository.findById(shipment.getId())
                .map(existing -> {
                    mapper.updateEntity(shipment, existing);
                    return existing;
                })
                .orElseGet(() -> mapper.toEntity(shipment));

        ShipmentEntity saved = repository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Shipment> findByTrackingNumber(String trackingNumber) {
        return repository.findByTrackingNumber(trackingNumber)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Shipment> findById(UUID id) {
        return repository.findById(id)
            .map(mapper::toDomain);
    }
}
