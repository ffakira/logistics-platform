package dev.abacaxi.siscomexintegration.domain.model;

import dev.abacaxi.siscomexintegration.domain.exception.InvalidDeclarationTransitionException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class CustomsDeclaration {

    private final UUID id;
    private final DeclarationType type;
    private final String declarationNumber;
    private final Instant createdAt;

    private DeclarationStatus status;
    private Instant updatedAt;

    private CustomsDeclaration(
            UUID id,
            DeclarationType type,
            String declarationNumber,
            DeclarationStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "Declaration ID is required");
        this.type = Objects.requireNonNull(type, "Declaration type is required");
        this.declarationNumber = validateDeclarationNumber(declarationNumber);
        this.status = Objects.requireNonNull(status, "Declaration status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Creation timestamp is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Update timestamp is required");
    }

    public static CustomsDeclaration register(
            DeclarationType type,
            String declarationNumber
    ) {
        Instant now = Instant.now();

        return new CustomsDeclaration(
                UUID.randomUUID(),
                type,
                declarationNumber,
                DeclarationStatus.REGISTERED,
                now,
                now
        );
    }

    public static CustomsDeclaration reconstitute(
            UUID id,
            DeclarationType type,
            String declarationNumber,
            DeclarationStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new CustomsDeclaration(
                id,
                type,
                declarationNumber,
                status,
                createdAt,
                updatedAt
        );
    }

    public void updateStatus(DeclarationStatus newStatus) {
        Objects.requireNonNull(newStatus, "New declaration status is required");

        if (status == newStatus) {
            return;
        }

        if (!canTransitionTo(newStatus)) {
            throw new InvalidDeclarationTransitionException(
                    "Cannot transition declaration from %s to %s"
                            .formatted(status, newStatus)
            );
        }

        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    private boolean canTransitionTo(DeclarationStatus newStatus) {
        return switch (status) {
            case REGISTERED -> switch (newStatus) {
                case PROCESSING, UNDER_REVIEW, CLEARED, REJECTED, CANCELLED -> true;
                default -> false;
            };
            case PROCESSING -> switch (newStatus) {
                case UNDER_REVIEW, CLEARED, REJECTED, CANCELLED -> true;
                default -> false;
            };
            case UNDER_REVIEW -> switch (newStatus) {
                case PROCESSING, CLEARED, REJECTED, CANCELLED -> true;
                default -> false;
            };
            case CLEARED, REJECTED, CANCELLED -> false;
        };
    }

    private static String validateDeclarationNumber(String declarationNumber) {
        Objects.requireNonNull(declarationNumber, "Declaration number is required");

        String normalized = declarationNumber.trim();

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Declaration number cannot be blank");
        }

        return normalized;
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
