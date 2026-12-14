package dev.abacaxi.importmanagement.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dev.abacaxi.importmanagement.domain.model.ShipmentStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "shipments")
public class ShipmentEntity {

    @Id
    private UUID id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(name = "carrier_id", nullable = false)
    private UUID carrierId;

    @Column(name = "carrier_reference", length = 100)
    private String carrierReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "weight_kg", nullable = false, precision = 12, scale = 3)
    private java.math.BigDecimal weightKg;

    @Column(name = "length_cm", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal lengthCm;

    @Column(name = "width_cm", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal widthCm;

    @Column(name = "height_cm", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal heightCm;

    @Column(name = "origin_country_code", nullable = false, columnDefinition = "CHAR(2)")
    private String originCountryCode;

    @Column(name = "destination_country_code", nullable = false, columnDefinition = "CHAR(2)")
    private String destinationCountryCode;

    @Column(name = "accepted_at", nullable = false)
    private Instant acceptedAt;

    @Column(name = "estimated_delivery_at")
    private Instant estimatedDeliveryAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @OneToMany(
            mappedBy = "shipment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ShipmentAddressEntity> addresses = new ArrayList<>();

    @OneToMany(
            mappedBy = "shipment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("occurredAt ASC, recordedAt ASC")
    private List<TrackingEventEntity> trackingEvents = new ArrayList<>();

    public ShipmentEntity() {
    }

    public void addAddress(ShipmentAddressEntity address) {
        addresses.add(address);
        address.setShipment(this);
    }

    public void addTrackingEvent(TrackingEventEntity event) {
        trackingEvents.add(event);
        event.setShipment(this);
    }

    public void clearAddresses() {
        addresses.forEach(address -> address.setShipment(null));
        addresses.clear();
    }

    public void clearTrackingEvents() {
        trackingEvents.forEach(event -> event.setShipment(null));
        trackingEvents.clear();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public UUID getCarrierId() {
        return carrierId;
    }

    public void setCarrierId(UUID carrierId) {
        this.carrierId = carrierId;
    }

    public String getCarrierReference() {
        return carrierReference;
    }

    public void setCarrierReference(String carrierReference) {
        this.carrierReference = carrierReference;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public java.math.BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(java.math.BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public java.math.BigDecimal getLengthCm() {
        return lengthCm;
    }

    public void setLengthCm(java.math.BigDecimal lengthCm) {
        this.lengthCm = lengthCm;
    }

    public java.math.BigDecimal getWidthCm() {
        return widthCm;
    }

    public void setWidthCm(java.math.BigDecimal widthCm) {
        this.widthCm = widthCm;
    }

    public java.math.BigDecimal getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(java.math.BigDecimal heightCm) {
        this.heightCm = heightCm;
    }

    public String getOriginCountryCode() {
        return originCountryCode;
    }

    public void setOriginCountryCode(String originCountryCode) {
        this.originCountryCode = originCountryCode;
    }

    public String getDestinationCountryCode() {
        return destinationCountryCode;
    }

    public void setDestinationCountryCode(String destinationCountryCode) {
        this.destinationCountryCode = destinationCountryCode;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Instant acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Instant getEstimatedDeliveryAt() {
        return estimatedDeliveryAt;
    }

    public void setEstimatedDeliveryAt(Instant estimatedDeliveryAt) {
        this.estimatedDeliveryAt = estimatedDeliveryAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Long getVersion() {
        return version;
    }

    public List<ShipmentAddressEntity> getAddresses() {
        return addresses;
    }

    public List<TrackingEventEntity> getTrackingEvents() {
        return trackingEvents;
    }
}
