package dev.abacaxi.importmanagement.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RegisterShipmentCommand(
        String trackingNumber,
        UUID carrierId,
        String carrierReference,
        Package packageDetails,
        Address sender,
        Address recipient,
        String originCountryCode,
        String destinationCountryCode,
        Instant estimatedDeliveryAt
) {
    public record Package(
            String description,
            BigDecimal weightKg,
            BigDecimal lengthCm,
            BigDecimal widthCm,
            BigDecimal heightCm
    ) {}

    public record Address(
            String fullName,
            String phoneNumber,
            String addressLine1,
            String addressLine2,
            String city,
            String region,
            String postalCode,
            String countryCode
    ) {}
}
