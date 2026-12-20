package dev.abacaxi.importmanagement.application.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.exception.ImportOperationNotFoundException;
import dev.abacaxi.importmanagement.application.port.in.AssociateDuimpUseCase;
import dev.abacaxi.importmanagement.application.port.out.ImportOperationRepository;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;

@Service
public class AssociateDuimpService implements AssociateDuimpUseCase {

    private final ImportOperationRepository repository;

    public AssociateDuimpService(
            ImportOperationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public ImportOperation associate(
            UUID operationId,
            String declarationNumber
    ) {
        if (operationId == null) {
            throw new IllegalArgumentException("Operation ID is required");
        }

        ImportOperation operation = repository.findById(operationId)
                .orElseThrow(() ->
                        new ImportOperationNotFoundException(operationId)
                );

        operation.associateDeclaration(declarationNumber);

        return repository.save(operation);
    }
}
