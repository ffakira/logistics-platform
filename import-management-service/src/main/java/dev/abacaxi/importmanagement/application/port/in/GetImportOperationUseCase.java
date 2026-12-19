package dev.abacaxi.importmanagement.application.port.in;

import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ImportOperation;

public interface GetImportOperationUseCase {

    ImportOperation get(UUID operationId);
}
