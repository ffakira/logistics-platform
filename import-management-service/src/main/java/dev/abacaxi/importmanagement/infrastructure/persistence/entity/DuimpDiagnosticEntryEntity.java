package dev.abacaxi.importmanagement.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Entity
@Table(name = "duimp_diagnostic_entries", schema = "import_management")
public class DuimpDiagnosticEntryEntity {

    @Id
    private UUID id;

    @Column(name = "snapshot_id", nullable = false)
    private UUID snapshotId;

    @Column(name = "item_number", length = 100)
    private String itemNumber;

    @Column(length = 50)
    private String severity;

    @Column(name = "diagnostic_code", length = 100)
    private String diagnosticCode;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "source_system", length = 150)
    private String sourceSystem;

    @Column(name = "processing_status", length = 100)
    private String processingStatus;

    @Column(name = "detail_url", columnDefinition = "text")
    private String detailUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_entry", nullable = false, columnDefinition = "jsonb")
    private JsonNode rawEntry;

    protected DuimpDiagnosticEntryEntity() {
    }

    public DuimpDiagnosticEntryEntity(
            UUID snapshotId,
            String itemNumber,
            String severity,
            String diagnosticCode,
            String description,
            String sourceSystem,
            String processingStatus,
            String detailUrl,
            JsonNode rawEntry
    ) {
        this.id = UUID.randomUUID();
        this.snapshotId = snapshotId;
        this.itemNumber = itemNumber;
        this.severity = severity;
        this.diagnosticCode = diagnosticCode;
        this.description = description;
        this.sourceSystem = sourceSystem;
        this.processingStatus = processingStatus;
        this.detailUrl = detailUrl;
        this.rawEntry = rawEntry;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSnapshotId() {
        return snapshotId;
    }
}
