package dev.abacaxi.importmanagement.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.exception.InvalidShipmentTransitionException;

public class Shipment {

    private final UUID id;
    private final String trackingNumber;
    private final UUID carrierId;
    private final String carrierReference;

    private final PackageDetails packageDetails;
    private final ShipmentAddress sender;
    private final ShipmentAddress recipient;

    private final String originCountryCode;
    private final String destinationCountryCode;

    private final Instant acceptedAt;
    private final Instant estimatedDeliveryAt;

    private ShipmentStatus status;
    private Instant deliveredAt;

    private final List<TrackingEvent> trackingEvents = new ArrayList<>();

    private Shipment(
            UUID id,
            String trackingNumber,
            UUID carrierId,
            String carrierReference,
            PackageDetails packageDetails,
            ShipmentAddress sender,
            ShipmentAddress recipient,
            String originCountryCode,
            String destinationCountryCode,
            Instant acceptedAt,
            Instant estimatedDeliveryAt
    ) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.carrierId = carrierId;
        this.carrierReference = carrierReference;
        this.packageDetails = packageDetails;
        this.sender = sender;
        this.recipient = recipient;
        this.originCountryCode = originCountryCode;
        this.destinationCountryCode = destinationCountryCode;
        this.acceptedAt = acceptedAt;
        this.estimatedDeliveryAt = estimatedDeliveryAt;
        this.status = ShipmentStatus.ACCEPTED;
    }

    public static Shipment accept(
            String trackingNumber,
            UUID carrierId,
            String carrierReference,
            PackageDetails packageDetails,
            ShipmentAddress sender,
            ShipmentAddress recipient,
            String originCountryCode,
            String destinationCountryCode,
            Instant acceptedAt,
            Instant estimatedDeliveryAt
    ) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException("Tracking number is required");
        }

        if (carrierId == null) {
            throw new IllegalArgumentException("Carrier ID is required");
        }

        if (packageDetails == null || sender == null || recipient == null) {
            throw new IllegalArgumentException("Package details and addresses are required");
        }

        if (sender.role() != ShipmentAddressRole.SENDER
                || recipient.role() != ShipmentAddressRole.RECIPIENT) {
            throw new IllegalArgumentException("Invalid shipment address roles");
        }

        if (!isValidCountryCode(originCountryCode)
                || !isValidCountryCode(destinationCountryCode)) {
            throw new IllegalArgumentException("Valid origin and destination country codes are required");
        }

        if (originCountryCode.equals(destinationCountryCode)) {
            throw new IllegalArgumentException("Origin and destination countries must differ");
        }

        if (acceptedAt == null) {
            throw new IllegalArgumentException("Acceptance timestamp is required");
        }

        Shipment shipment = new Shipment(
                UUID.randomUUID(),
                trackingNumber,
                carrierId,
                carrierReference,
                packageDetails,
                sender,
                recipient,
                originCountryCode,
                destinationCountryCode,
                acceptedAt,
                estimatedDeliveryAt
        );

        shipment.trackingEvents.add(
                TrackingEvent.accepted(
                        "Shipment accepted by carrier",
                        acceptedAt
                )
        );

        return shipment;
    }

    public static Shipment reconstitute(
            UUID id,
            String trackingNumber,
            UUID carrierId,
            String carrierReference,
            PackageDetails packageDetails,
            ShipmentAddress sender,
            ShipmentAddress recipient,
            String originCountryCode,
            String destinationCountryCode,
            Instant acceptedAt,
            Instant estimatedDeliveryAt,
            ShipmentStatus status,
            Instant deliveredAt,
            List<TrackingEvent> trackingEvents
    ) {
        if (id == null || status == null || trackingEvents == null) {
            throw new IllegalArgumentException("Shipment identity, status and tracking history are required");
        }

        Shipment shipment = new Shipment(
                id,
                trackingNumber,
                carrierId,
                carrierReference,
                packageDetails,
                sender,
                recipient,
                originCountryCode,
                destinationCountryCode,
                acceptedAt,
                estimatedDeliveryAt
        );

        shipment.status = status;
        shipment.deliveredAt = deliveredAt;
        shipment.trackingEvents.addAll(trackingEvents);

        return shipment;
    }

    public void transitionTo(
            ShipmentStatus newStatus,
            String description,
            String location,
            String countryCode,
            TrackingEventSource source,
            Instant occurredAt
    ) {
        if (newStatus == null || !isValidTransition(newStatus)) {
            throw new InvalidShipmentTransitionException(
                    "Cannot transition shipment from " + status + " to " + newStatus
            );
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }

        if (source == null || occurredAt == null) {
            throw new IllegalArgumentException("Event source and timestamp are required");
        }

        this.status = newStatus;

        if (newStatus == ShipmentStatus.DELIVERED) {
            this.deliveredAt = occurredAt;
        }

        this.trackingEvents.add(
                new TrackingEvent(
                        UUID.randomUUID(),
                        newStatus,
                        description,
                        location,
                        countryCode,
                        source,
                        null,
                        occurredAt,
                        Instant.now()
                )
        );
    }

    public boolean recordCustomsDeclarationStatusChange(
            String description,
            String externalEventId,
            Instant occurredAt
    ) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }

        if (externalEventId == null || externalEventId.isBlank()) {
            throw new IllegalArgumentException("External event ID is required");
        }

        if (occurredAt == null) {
            throw new IllegalArgumentException("Event timestamp is required");
        }

        boolean alreadyRecorded = trackingEvents.stream()
                .anyMatch(event ->
                        event.source() == TrackingEventSource.CUSTOMS
                                && externalEventId.equals(event.externalEventId())
                );

        if (alreadyRecorded) {
            return false;
        }

        trackingEvents.add(new TrackingEvent(
                UUID.randomUUID(),
                ShipmentStatus.CUSTOMS_CLEARANCE,
                description,
                null,
                null,
                TrackingEventSource.CUSTOMS,
                externalEventId,
                occurredAt,
                Instant.now()
        ));

        return true;
    }

    private boolean isValidTransition(ShipmentStatus newStatus) {
        return switch (status) {
            case ACCEPTED ->
                    newStatus == ShipmentStatus.IN_TRANSIT;

            case IN_TRANSIT ->
                    newStatus == ShipmentStatus.CUSTOMS_CLEARANCE
                            || newStatus == ShipmentStatus.OUT_FOR_DELIVERY
                            || newStatus == ShipmentStatus.EXCEPTION;

            case CUSTOMS_CLEARANCE ->
                    newStatus == ShipmentStatus.IN_TRANSIT
                            || newStatus == ShipmentStatus.EXCEPTION;

            case OUT_FOR_DELIVERY ->
                    newStatus == ShipmentStatus.DELIVERED
                            || newStatus == ShipmentStatus.DELIVERY_FAILED;

            case DELIVERY_FAILED ->
                    newStatus == ShipmentStatus.OUT_FOR_DELIVERY
                            || newStatus == ShipmentStatus.RETURN_TO_SENDER;

            case EXCEPTION ->
                    newStatus == ShipmentStatus.IN_TRANSIT
                            || newStatus == ShipmentStatus.RETURN_TO_SENDER;

            case DELIVERED, RETURN_TO_SENDER -> false;
        };
    }

    private static boolean isValidCountryCode(String countryCode) {
        return countryCode != null && countryCode.matches("[A-Z]{2}");
    }

    public UUID getId() { return id; }
    public String getTrackingNumber() { return trackingNumber; }
    public UUID getCarrierId() { return carrierId; }
    public String getCarrierReference() { return carrierReference; }
    public PackageDetails getPackageDetails() { return packageDetails; }
    public ShipmentAddress getSender() { return sender; }
    public ShipmentAddress getRecipient() { return recipient; }
    public String getOriginCountryCode() { return originCountryCode; }
    public String getDestinationCountryCode() { return destinationCountryCode; }
    public ShipmentStatus getStatus() { return status; }
    public List<TrackingEvent> getTrackingEvents() { return List.copyOf(trackingEvents); }
    public Instant getAcceptedAt() { return acceptedAt; }
    public Instant getEstimatedDeliveryAt() { return estimatedDeliveryAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
}
