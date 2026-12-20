package dev.abacaxi.importmanagement.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ImportOperation;

public interface ImportOperationRepository {

    ImportOperation save(ImportOperation operation);

    Optional<ImportOperation> findById(UUID id);

    List<ImportOperation> findAllByDeclarationNumber(String declarationNumber);
}
