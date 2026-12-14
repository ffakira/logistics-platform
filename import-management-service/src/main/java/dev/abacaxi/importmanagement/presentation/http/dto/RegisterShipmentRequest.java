package dev.abacaxi.importmanagement.presentation.http.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterShipmentRequest(
        @NotBlank
        @Size(max = 50)
        String trackingNumber,

        @NotNull
        UUID carrierId,

        @Size(max = 100)
        String carrierReference,

        @NotNull
        @Valid
        PackageRequest packageDetails,

        @NotNull
        @Valid
        AddressRequest sender,

        @NotNull
        @Valid
        AddressRequest recipient,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        String originCountryCode,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        String destinationCountryCode,

        Instant estimatedDeliveryAt
) {
    public record PackageRequest(
            @NotBlank
            @Size(max = 500)
            String description,

            @NotNull
            @DecimalMin("0.001")
            BigDecimal weightKg,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal lengthCm,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal widthCm,

            @NotNull
            @DecimalMin("0.01")
            BigDecimal heightCm
    ) {}

    public record AddressRequest(
            @NotBlank
            @Size(max = 150)
            String fullName,

            @Size(max = 30)
            String phoneNumber,

            @NotBlank
            @Size(max = 200)
            String addressLine1,

            @Size(max = 200)
            String addressLine2,

            @NotBlank
            @Size(max = 100)
            String city,

            @Size(max = 100)
            String region,

            @Size(max = 30)
            String postalCode,

            @NotBlank
            @Pattern(regexp = "[A-Z]{2}")
            String countryCode
    ) {}
}
