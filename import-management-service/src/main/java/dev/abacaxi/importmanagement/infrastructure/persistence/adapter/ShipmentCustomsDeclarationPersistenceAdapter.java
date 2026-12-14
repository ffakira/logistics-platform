package dev.abacaxi.importmanagement.infrastructure.persistence.adapter;

import java.util.List;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.application.service.ShipmentCustomsDeclarationAlreadyAssociatedException;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentCustomsDeclarationEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.repository.SpringDataShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.infrastructure.persistence.mapper.ShipmentCustomsDeclarationPersistenceMapper;

@Repository
public class ShipmentCustomsDeclarationPersistenceAdapter
        implements ShipmentCustomsDeclarationRepository {

    private static final String UNIQUE_CONSTRAINT =
            "uq_shipment_customs_declaration";

    private final SpringDataShipmentCustomsDeclarationRepository repository;
    private final ShipmentCustomsDeclarationPersistenceMapper mapper;

    public ShipmentCustomsDeclarationPersistenceAdapter(
            SpringDataShipmentCustomsDeclarationRepository repository,
            ShipmentCustomsDeclarationPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ShipmentCustomsDeclaration save(
            UUID shipmentId,
            UUID declarationId,
            String declarationType,
            String declarationNumber
    ) {
        ShipmentCustomsDeclarationEntity entity = mapper.toEntity(
                shipmentId,
                declarationId,
                declarationType,
                declarationNumber
        );

        try {
            ShipmentCustomsDeclarationEntity saved =
                    repository.saveAndFlush(entity);

            return mapper.toDomain(saved);

        } catch (DataIntegrityViolationException exception) {
            if (isDuplicateAssociation(exception)) {
                throw new ShipmentCustomsDeclarationAlreadyAssociatedException();
            }

            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentCustomsDeclaration> findByShipmentId(UUID shipmentId) {
        return repository
                .findAllByShipmentIdOrderByCreatedAtAscIdAsc(shipmentId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentCustomsDeclaration> findByDeclarationId(UUID declarationId) {
        return repository
                .findAllByDeclarationIdOrderByCreatedAtAscIdAsc(declarationId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    private boolean isDuplicateAssociation(Throwable exception) {
        Throwable current = exception;

        while (current != null) {
            if (current instanceof ConstraintViolationException violation) {
                return UNIQUE_CONSTRAINT.equals(violation.getConstraintName());
            }

            current = current.getCause();
        }

        return false;
    }
}
