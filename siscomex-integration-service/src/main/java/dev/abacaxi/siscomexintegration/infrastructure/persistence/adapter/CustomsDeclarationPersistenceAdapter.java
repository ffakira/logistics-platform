package dev.abacaxi.siscomexintegration.infrastructure.persistence.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import dev.abacaxi.siscomexintegration.application.port.out.CustomsDeclarationRepository;
import dev.abacaxi.siscomexintegration.domain.model.CustomsDeclaration;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.entity.CustomsDeclarationEntity;
import dev.abacaxi.siscomexintegration.infrastructure.persistence.repository.SpringDataCustomsDeclarationRepository;

@Repository
public class CustomsDeclarationPersistenceAdapter
        implements CustomsDeclarationRepository {

    private final SpringDataCustomsDeclarationRepository repository;

    public CustomsDeclarationPersistenceAdapter(
            SpringDataCustomsDeclarationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public CustomsDeclaration save(CustomsDeclaration declaration) {
        CustomsDeclarationEntity entity = new CustomsDeclarationEntity(
                declaration.getId(),
                declaration.getType(),
                declaration.getDeclarationNumber(),
                declaration.getStatus(),
                declaration.getCreatedAt(),
                declaration.getUpdatedAt()
        );

        repository.save(entity);

        return declaration;
    }

    @Override
    public Optional<CustomsDeclaration> findById(UUID id) {
        return repository.findById(id)
                .map(entity -> CustomsDeclaration.reconstitute(
                        entity.getId(),
                        entity.getType(),
                        entity.getDeclarationNumber(),
                        entity.getStatus(),
                        entity.getCreatedAt(),
                        entity.getUpdatedAt()
                ));
    }

    @Override
    public Optional<CustomsDeclaration> findByTypeAndDeclarationNumber(
            DeclarationType type,
            String declarationNumber
    ) {
        return repository.findByTypeAndDeclarationNumber(type, declarationNumber)
                .map(entity -> CustomsDeclaration.reconstitute(
                        entity.getId(),
                        entity.getType(),
                        entity.getDeclarationNumber(),
                        entity.getStatus(),
                        entity.getCreatedAt(),
                        entity.getUpdatedAt()
                ));
    }

}
