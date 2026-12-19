package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.port.in.CreateImportOperationUseCase;
import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportMode;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;

@Service
public class CreateImportOperationService
        implements CreateImportOperationUseCase {

    private final ImportOperationRepository repository;

    public CreateImportOperationService(
            ImportOperationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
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
}
