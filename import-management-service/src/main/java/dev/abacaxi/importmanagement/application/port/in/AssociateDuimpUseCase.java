package dev.abacaxi.importmanagement.application.port.in;

import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ImportOperation;

public interface AssociateDuimpUseCase {

    ImportOperation associate(UUID operationId, String declarationNumber);
}
