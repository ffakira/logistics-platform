package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.importmanagement.application.port.out.DuimpDiagnosticSnapshotRepository;
import dev.abacaxi.importmanagement.domain.model.ImportOperation;
import tools.jackson.databind.JsonNode;

@Service
public class PersistDuimpDiagnosticSnapshotService {

    private final DuimpDiagnosticSnapshotRepository snapshotRepository;

    public PersistDuimpDiagnosticSnapshotService(
            DuimpDiagnosticSnapshotRepository snapshotRepository
    ) {
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public UUID persist(
            ImportOperation operation,
            String declarationNumber,
            String declarationVersion,
            JsonNode responsePayload
    ) {
        if (operation == null) {
            throw new IllegalArgumentException("Import operation is required");
        }

        requireValue(declarationNumber, "DUIMP number");
        requireValue(declarationVersion, "DUIMP version");

        if (responsePayload == null || responsePayload.isNull()) {
            throw new IllegalArgumentException(
                    "Diagnostic response payload is required"
            );
        }

        String associatedDeclaration = operation.getDeclarationNumber();

        if (associatedDeclaration == null
                || !associatedDeclaration.equals(declarationNumber.trim())) {
            throw new IllegalArgumentException(
                    "Diagnostic declaration does not match the import operation"
            );
        }

        return snapshotRepository.save(
                operation.getId(),
                declarationNumber.trim(),
                declarationVersion.trim(),
                responsePayload,
                Instant.now(),
                List.of()
        );
    }

    private void requireValue(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
