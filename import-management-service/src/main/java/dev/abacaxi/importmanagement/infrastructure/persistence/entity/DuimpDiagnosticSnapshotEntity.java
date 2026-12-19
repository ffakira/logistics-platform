package dev.abacaxi.importmanagement.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "duimp_diagnostic_snapshots", schema = "import_management")
public class DuimpDiagnosticSnapshotEntity {

    @Id
    private UUID id;

    @Column(name = "operation_id", nullable = false)
    private UUID operationId;

    @Column(name = "declaration_number", nullable = false, length = 100)
    private String declarationNumber;

    @Column(name = "declaration_version", nullable = false, length = 30)
    private String declarationVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_payload", nullable = false, columnDefinition = "jsonb")
    private JsonNode responsePayload;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    protected DuimpDiagnosticSnapshotEntity() {
    }

    public DuimpDiagnosticSnapshotEntity(
            UUID operationId,
            String declarationNumber,
            String declarationVersion,
            JsonNode responsePayload,
            Instant fetchedAt
    ) {
        this.id = UUID.randomUUID();
        this.operationId = operationId;
        this.declarationNumber = declarationNumber;
        this.declarationVersion = declarationVersion;
        this.responsePayload = responsePayload;
        this.fetchedAt = fetchedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }
}
