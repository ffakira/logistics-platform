package dev.abacaxi.importmanagement.presentation.http.dto.response;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import dev.abacaxi.importmanagement.domain.model.ImportMode;
import dev.abacaxi.importmanagement.domain.model.ImportOperationStatus;

public record ImportOperationResponse(
        UUID id,
        ImportMode mode,
        String declarationNumber,
        ImportOperationStatus status,
        Instant createdAt,
        boolean spreadsheetAttached,
        int totalItems,
        int validItems,
        int invalidItems,
        int registeredItems,
        int registrationFailedItems,
        Instant validationCompletedAt,
        Instant registrationStartedAt,
        Instant registrationCompletedAt,
        Instant failedAt,
        String failureReason
) {
    public static ImportOperationResponse from(ImportOperation operation) {
        return new ImportOperationResponse(
                operation.getId(),
                operation.getMode(),
                operation.getDeclarationNumber(),
                operation.getStatus(),
                operation.getCreatedAt(),
                operation.getSpreadsheet() != null,
                operation.getTotalItems(),
                operation.getValidItems(),
                operation.getInvalidItems(),
                operation.getRegisteredItems(),
                operation.getRegistrationFailedItems(),
                operation.getValidationCompletedAt(),
                operation.getRegistrationStartedAt(),
                operation.getRegistrationCompletedAt(),
                operation.getFailedAt(),
                operation.getFailureReason()
        );
    }
}
