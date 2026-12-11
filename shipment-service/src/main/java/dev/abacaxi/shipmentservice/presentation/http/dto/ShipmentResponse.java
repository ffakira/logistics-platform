package dev.abacaxi.shipmentservice.presentation.http.dto;

import java.time.Instant;
import java.util.UUID;

import dev.abacaxi.shipmentservice.domain.model.Shipment;
import dev.abacaxi.shipmentservice.domain.model.ShipmentStatus;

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
        Instant deliveredAt
) {
    public static ShipmentResponse from(Shipment shipment) {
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
                shipment.getDeliveredAt()
        );
    }
}
