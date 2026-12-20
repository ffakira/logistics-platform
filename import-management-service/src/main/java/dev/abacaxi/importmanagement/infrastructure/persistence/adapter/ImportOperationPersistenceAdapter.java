package dev.abacaxi.importmanagement.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportOperationEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.repository.SpringDataImportOperationRepository;

@Repository
public class ImportOperationPersistenceAdapter
        implements ImportOperationRepository {

    private final SpringDataImportOperationRepository repository;

    public ImportOperationPersistenceAdapter(
            SpringDataImportOperationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public ImportOperation save(ImportOperation operation) {
        ImportOperationEntity entity = ImportOperationEntity.from(operation);

        return repository.save(entity).toDomain();
    }

    @Override
    public Optional<ImportOperation> findById(UUID id) {
        return repository.findById(id)
                .map(ImportOperationEntity::toDomain);
    }

    @Override
    public List<ImportOperation> findAllByDeclarationNumber(String declarationNumber) {
        return repository.findAllByDeclarationNumber(declarationNumber).stream()
            .map(ImportOperationEntity::toDomain)
            .toList();
    }
}
