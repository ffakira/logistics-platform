package dev.abacaxi.importmanagement.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.abacaxi.importmanagement.application.model.NormalizedDuimpDiagnosticEntry;
import tools.jackson.databind.JsonNode;

public interface DuimpDiagnosticSnapshotRepository {

    UUID save(
            UUID operationId,
            String declarationNumber,
            String declarationVersion,
            JsonNode responsePayload,
            Instant fetchedAt,
            List<NormalizedDuimpDiagnosticEntry> entries
    );
}
