package dev.abacaxi.importmanagement.application.service;

import dev.abacaxi.importmanagement.application.model.NormalizedDuimpDiagnosticEntry;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticEntryEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticSnapshotEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.repository.DuimpDiagnosticEntryRepository;
import dev.abacaxi.importmanagement.infrastructure.persistence.repository.DuimpDiagnosticSnapshotRepository;
import dev.abacaxi.importmanagement.infrastructure.persistence.repository.ImportOperationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PersistDuimpDiagnosticSnapshotService {

    private final ImportOperationRepository operationRepository;
    private final DuimpDiagnosticSnapshotRepository snapshotRepository;
    private final DuimpDiagnosticEntryRepository entryRepository;

    public PersistDuimpDiagnosticSnapshotService(
            ImportOperationRepository operationRepository,
            DuimpDiagnosticSnapshotRepository snapshotRepository,
            DuimpDiagnosticEntryRepository entryRepository
    ) {
        this.operationRepository = operationRepository;
        this.snapshotRepository = snapshotRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional
    public UUID persist(
            UUID operationId,
            String declarationNumber,
            String declarationVersion,
            JsonNode responsePayload,
            List<NormalizedDuimpDiagnosticEntry> entries
    ) {
        if (operationId == null) {
            throw new IllegalArgumentException("Operation ID is required");
        }

        if (declarationNumber == null || declarationNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Declaration number is required"
            );
        }

        if (declarationVersion == null || declarationVersion.isBlank()) {
            throw new IllegalArgumentException(
                    "Declaration version is required"
            );
        }

        if (responsePayload == null || responsePayload.isNull()) {
            throw new IllegalArgumentException(
                    "Diagnostic response payload is required"
            );
        }

        if (entries == null) {
            throw new IllegalArgumentException(
                    "Diagnostic entries are required"
            );
        }

        var operation = operationRepository.findById(operationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Import operation not found: " + operationId
                ));

        String associatedDeclaration = operation.getDeclarationNumber();

        if (associatedDeclaration != null
                && !associatedDeclaration.equals(declarationNumber.trim())) {
            throw new IllegalArgumentException(
                    "Diagnostic declaration does not match the import operation"
            );
        }

        Instant fetchedAt = Instant.now();

        var snapshot = new DuimpDiagnosticSnapshotEntity(
                operationId,
                declarationNumber.trim(),
                declarationVersion.trim(),
                responsePayload,
                fetchedAt
        );

        snapshotRepository.save(snapshot);

        List<DuimpDiagnosticEntryEntity> diagnosticEntries = entries.stream()
                .map(entry -> new DuimpDiagnosticEntryEntity(
                        snapshot.getId(),
                        entry.itemNumber(),
                        entry.severity(),
                        entry.diagnosticCode(),
                        entry.description(),
                        entry.sourceSystem(),
                        entry.processingStatus(),
                        entry.detailUrl(),
                        entry.rawEntry()
                ))
                .toList();

        if (!diagnosticEntries.isEmpty()) {
            entryRepository.saveAll(diagnosticEntries);
        }

        return snapshot.getId();
    }
}
