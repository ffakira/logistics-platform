package dev.abacaxi.importmanagement.domain.model;

public record ShipmentAddress(
        ShipmentAddressRole role,
        String fullName,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String region,
        String postalCode,
        String countryCode
) {
    public ShipmentAddress {
        if (role == null) {
            throw new IllegalArgumentException("Address role is required");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (addressLine1 == null || addressLine1.isBlank()) {
            throw new IllegalArgumentException("Address line 1 is required");
        }

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        if (countryCode == null || !countryCode.matches("[A-Z]{2}")) {
            throw new IllegalArgumentException("A valid ISO country code is required");
        }
    }
}
