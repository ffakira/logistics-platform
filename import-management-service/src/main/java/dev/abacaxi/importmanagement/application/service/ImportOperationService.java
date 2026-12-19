package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.exception.ImportOperationNotFoundException;
import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportMode;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;

@Service
public class ImportOperationService {

    private final ImportOperationRepository repository;

    public ImportOperationService(ImportOperationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ImportOperation create(
            ImportMode mode,
            String declarationNumber
    ) {
        ImportOperation operation = ImportOperation.create(
                mode,
                declarationNumber,
                Instant.now()
        );

        return repository.save(operation);
    }

    @Transactional(readOnly = true)
    public ImportOperation get(UUID operationId) {
        if (operationId == null) {
            throw new IllegalArgumentException("Operation ID is required");
        }

        return repository.findById(operationId)
                .orElseThrow(() -> new ImportOperationNotFoundException(operationId));
    }

    @Transactional
    public ImportOperation associateDuimp(
            UUID operationId,
            String declarationNumber
    ) {
        ImportOperation operation = get(operationId);

        operation.associateDeclaration(declarationNumber);

        return repository.save(operation);
    }
}
