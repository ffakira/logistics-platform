package dev.abacaxi.siscomexintegration.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.siscomexintegration.domain.model.DeclarationStatus;
import dev.abacaxi.siscomexintegration.domain.model.DeclarationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "customs_declarations",
        schema = "customs"
)
public class CustomsDeclarationEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeclarationType type;

    @Column(name = "declaration_number", nullable = false, length = 100)
    private String declarationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DeclarationStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CustomsDeclarationEntity() {
    }

    public CustomsDeclarationEntity(
            UUID id,
            DeclarationType type,
            String declarationNumber,
            DeclarationStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.type = type;
        this.declarationNumber = declarationNumber;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public DeclarationType getType() {
        return type;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public DeclarationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
