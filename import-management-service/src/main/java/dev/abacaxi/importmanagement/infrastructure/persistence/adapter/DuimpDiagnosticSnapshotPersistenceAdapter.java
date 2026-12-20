package dev.abacaxi.importmanagement.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import dev.abacaxi.importmanagement.application.model.NormalizedDuimpDiagnosticEntry;
import dev.abacaxi.importmanagement.application.port.out.DuimpDiagnosticSnapshotRepository;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticEntryEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.DuimpDiagnosticSnapshotEntity;
import tools.jackson.databind.JsonNode;

@Component
public class DuimpDiagnosticSnapshotPersistenceAdapter
        implements DuimpDiagnosticSnapshotRepository {

    private final dev.abacaxi.importmanagement.infrastructure.persistence.repository
            .DuimpDiagnosticSnapshotRepository snapshotRepository;

    private final dev.abacaxi.importmanagement.infrastructure.persistence.repository
            .DuimpDiagnosticEntryRepository entryRepository;

    public DuimpDiagnosticSnapshotPersistenceAdapter(
            dev.abacaxi.importmanagement.infrastructure.persistence.repository
                    .DuimpDiagnosticSnapshotRepository snapshotRepository,
            dev.abacaxi.importmanagement.infrastructure.persistence.repository
                    .DuimpDiagnosticEntryRepository entryRepository
    ) {
        this.snapshotRepository = snapshotRepository;
        this.entryRepository = entryRepository;
    }

    @Override
    public UUID save(
            UUID operationId,
            String declarationNumber,
            String declarationVersion,
            JsonNode responsePayload,
            Instant fetchedAt,
            List<NormalizedDuimpDiagnosticEntry> entries
    ) {
        var snapshot = new DuimpDiagnosticSnapshotEntity(
                operationId,
                declarationNumber,
                declarationVersion,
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
