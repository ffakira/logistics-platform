package dev.abacaxi.importmanagement.presentation.http.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.PackageDetails;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentAddress;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;
import dev.abacaxi.importmanagement.domain.model.ShipmentStatus;
import dev.abacaxi.importmanagement.domain.model.TrackingEvent;
import dev.abacaxi.importmanagement.domain.model.TrackingEventSource;

public record ShipmentResponse(
        UUID id,
        String trackingNumber,
        UUID carrierId,
        String carrierReference,
        ShipmentStatus status,
        String originCountryCode,
        String destinationCountryCode,
        Instant acceptedAt,
        Instant estimatedDeliveryAt,
        Instant deliveredAt,
        PackageDetailsResponse packageDetails,
        AddressResponse sender,
        AddressResponse recipient,
        List<TrackingEventResponse> trackingEvents,
        List<ShipmentCustomsDeclarationResponse> customsDeclarations
) {

    public static ShipmentResponse from(Shipment shipment) {
        return from(shipment, List.of());
    }

    public static ShipmentResponse from(
            Shipment shipment,
            List<ShipmentCustomsDeclaration> customsDeclarations
    ) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingNumber(),
                shipment.getCarrierId(),
                shipment.getCarrierReference(),
                shipment.getStatus(),
                shipment.getOriginCountryCode(),
                shipment.getDestinationCountryCode(),
                shipment.getAcceptedAt(),
                shipment.getEstimatedDeliveryAt(),
                shipment.getDeliveredAt(),
                PackageDetailsResponse.from(shipment.getPackageDetails()),
                AddressResponse.from(shipment.getSender()),
                AddressResponse.from(shipment.getRecipient()),
                shipment.getTrackingEvents()
                        .stream()
                        .map(TrackingEventResponse::from)
                        .toList(),
                customsDeclarations.stream()
                        .map(ShipmentCustomsDeclarationResponse::from)
                        .toList()
        );
    }

    public record PackageDetailsResponse(
            String description,
            BigDecimal weightKg,
            BigDecimal lengthCm,
            BigDecimal widthCm,
            BigDecimal heightCm
    ) {
        public static PackageDetailsResponse from(PackageDetails details) {
            return new PackageDetailsResponse(
                    details.description(),
                    details.weightKg(),
                    details.lengthCm(),
                    details.widthCm(),
                    details.heightCm()
            );
        }
    }

    public record AddressResponse(
            String fullName,
            String phoneNumber,
            String addressLine1,
            String addressLine2,
            String city,
            String region,
            String postalCode,
            String countryCode
    ) {
        public static AddressResponse from(ShipmentAddress address) {
            return new AddressResponse(
                    address.fullName(),
                    address.phoneNumber(),
                    address.addressLine1(),
                    address.addressLine2(),
                    address.city(),
                    address.region(),
                    address.postalCode(),
                    address.countryCode()
            );
        }
    }

    public record TrackingEventResponse(
            UUID id,
            ShipmentStatus eventType,
            String description,
            String location,
            String countryCode,
            TrackingEventSource source,
            Instant occurredAt,
            Instant recordedAt
    ) {
        public static TrackingEventResponse from(TrackingEvent event) {
            return new TrackingEventResponse(
                    event.id(),
                    event.eventType(),
                    event.description(),
                    event.location(),
                    event.countryCode(),
                    event.source(),
                    event.occurredAt(),
                    event.recordedAt()
            );
        }
    }
}
