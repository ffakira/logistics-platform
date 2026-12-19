package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ImportOperationEntity;


@Service
public class ImportOperationService {

    private final ImportOperationRepository repository;

    public ImportOperationService(ImportOperationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ImportOperation create(
            dev.abacaxi.importmanagement.domain.model.ImportMode mode,
            String declarationNumber
    ) {
        ImportOperation operation = ImportOperation.create(
                mode,
                declarationNumber,
                Instant.now()
        );

        return repository.save(ImportOperationEntity.from(operation)).toDomain();
    }

    @Transactional(readOnly = true)
    public ImportOperation get(UUID operationId) {
        return findEntity(operationId).toDomain();
    }

    @Transactional
    public ImportOperation associateDuimp(
            UUID operationId,
            String declarationNumber
    ) {
        ImportOperationEntity entity = findEntity(operationId);
        ImportOperation operation = entity.toDomain();

        operation.associateDeclaration(declarationNumber);

        entity.updateFrom(operation);

        return repository.save(entity).toDomain();
    }

    private ImportOperationEntity findEntity(UUID operationId) {
        if (operationId == null) {
            throw new IllegalArgumentException("Operation ID is required");
        }

        return repository.findById(operationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Import operation not found: " + operationId
                ));
    }
}
