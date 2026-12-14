package dev.abacaxi.siscomexintegration.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "customs_declaration_consultations",
        schema = "customs"
)
public class CustomsDeclarationConsultationEntity {

    @Id
    private UUID id;

    @Column(name = "declaration_id", nullable = false)
    private UUID declarationId;

    @Column(name = "declaration_version", nullable = false, length = 30)
    private String declarationVersion;

    @Column(name = "response_payload", nullable = false, columnDefinition = "TEXT")
    private String responsePayload;

    @Column(name = "consulted_at", nullable = false)
    private Instant consultedAt;

    protected CustomsDeclarationConsultationEntity() {
    }

    public CustomsDeclarationConsultationEntity(
            UUID id,
            UUID declarationId,
            String declarationVersion,
            String responsePayload,
            Instant consultedAt
    ) {
        this.id = id;
        this.declarationId = declarationId;
        this.declarationVersion = declarationVersion;
        this.responsePayload = responsePayload;
        this.consultedAt = consultedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getDeclarationId() {
        return declarationId;
    }

    public String getDeclarationVersion() {
        return declarationVersion;
    }

    public String getResponsePayload() {
        return responsePayload;
    }

    public Instant getConsultedAt() {
        return consultedAt;
    }

}
