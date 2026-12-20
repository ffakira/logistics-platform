package dev.abacaxi.importmanagement.application.model;

import tools.jackson.databind.JsonNode;

public record NormalizedDuimpDiagnosticEntry(
        String itemNumber,
        String severity,
        String diagnosticCode,
        String description,
        String sourceSystem,
        String processingStatus,
        String detailUrl,
        JsonNode rawEntry
) {
    public NormalizedDuimpDiagnosticEntry {
        if (rawEntry == null || rawEntry.isNull()) {
            throw new IllegalArgumentException(
                    "Raw diagnostic entry is required"
            );
        }
    }
}
