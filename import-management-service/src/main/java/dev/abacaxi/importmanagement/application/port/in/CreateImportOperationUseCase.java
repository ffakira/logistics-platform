package dev.abacaxi.importmanagement.application.port.in;

import dev.abacaxi.importmanagement.domain.model.ImportMode;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;

public interface CreateImportOperationUseCase {

    ImportOperation create(ImportMode mode, String declarationNumber);
}
