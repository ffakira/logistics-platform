package dev.abacaxi.importmanagement.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.exception.ImportOperationNotFoundException;
import dev.abacaxi.importmanagement.application.port.in.GetImportOperationUseCase;
import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;

@Service
public class GetImportOperationService
        implements GetImportOperationUseCase {

    private final ImportOperationRepository repository;

    public GetImportOperationService(
            ImportOperationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public ImportOperation get(UUID operationId) {
        if (operationId == null) {
            throw new IllegalArgumentException("Operation ID is required");
        }

        return repository.findById(operationId)
                .orElseThrow(() ->
                        new ImportOperationNotFoundException(operationId)
                );
    }
}
