package dev.abacaxi.importmanagement.domain.model;

import java.math.BigDecimal;

public record PackageDetails(
        String description,
        BigDecimal weightKg,
        BigDecimal lengthCm,
        BigDecimal widthCm,
        BigDecimal heightCm
) {
    public PackageDetails {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Package description is required");
        }

        if (weightKg == null || weightKg.signum() <= 0) {
            throw new IllegalArgumentException("Package weight must be positive");
        }

        if (lengthCm == null || lengthCm.signum() <= 0
                || widthCm == null || widthCm.signum() <= 0
                || heightCm == null || heightCm.signum() <= 0) {
            throw new IllegalArgumentException("Package dimensions must be positive");
        }
    }
}