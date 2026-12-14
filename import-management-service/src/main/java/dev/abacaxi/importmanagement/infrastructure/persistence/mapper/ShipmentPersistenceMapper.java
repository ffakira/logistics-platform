package dev.abacaxi.importmanagement.infrastructure.persistence.mapper;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import dev.abacaxi.importmanagement.domain.model.PackageDetails;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentAddress;
import dev.abacaxi.importmanagement.domain.model.ShipmentAddressRole;
import dev.abacaxi.importmanagement.domain.model.TrackingEvent;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentAddressEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.ShipmentEntity;
import dev.abacaxi.importmanagement.infrastructure.persistence.entity.TrackingEventEntity;

@Component
public class ShipmentPersistenceMapper {

    public ShipmentEntity toEntity(Shipment shipment) {
        ShipmentEntity entity = new ShipmentEntity();
        updateEntity(shipment, entity);
        return entity;
    }

    public void updateEntity(Shipment shipment, ShipmentEntity entity) {
        entity.setId(shipment.getId());
        entity.setTrackingNumber(shipment.getTrackingNumber());
        entity.setCarrierId(shipment.getCarrierId());
        entity.setCarrierReference(shipment.getCarrierReference());

        entity.setStatus(shipment.getStatus());
        entity.setDescription(shipment.getPackageDetails().description());
        entity.setWeightKg(shipment.getPackageDetails().weightKg());
        entity.setLengthCm(shipment.getPackageDetails().lengthCm());
        entity.setWidthCm(shipment.getPackageDetails().widthCm());
        entity.setHeightCm(shipment.getPackageDetails().heightCm());

        entity.setOriginCountryCode(shipment.getOriginCountryCode());
        entity.setDestinationCountryCode(shipment.getDestinationCountryCode());

        entity.setAcceptedAt(shipment.getAcceptedAt());
        entity.setEstimatedDeliveryAt(shipment.getEstimatedDeliveryAt());
        entity.setDeliveredAt(shipment.getDeliveredAt());

        synchronizeAddresses(shipment, entity);
        synchronizeTrackingEvents(shipment, entity);
    }

    public Shipment toDomain(ShipmentEntity entity) {
        Map<ShipmentAddressRole, ShipmentAddress> addresses =
                entity.getAddresses().stream()
                        .collect(Collectors.toMap(
                                ShipmentAddressEntity::getRole,
                                this::toDomainAddress
                        ));

        ShipmentAddress sender = addresses.get(ShipmentAddressRole.SENDER);
        ShipmentAddress recipient = addresses.get(ShipmentAddressRole.RECIPIENT);

        PackageDetails packageDetails = new PackageDetails(
                entity.getDescription(),
                entity.getWeightKg(),
                entity.getLengthCm(),
                entity.getWidthCm(),
                entity.getHeightCm()
        );

        return Shipment.reconstitute(
                entity.getId(),
                entity.getTrackingNumber(),
                entity.getCarrierId(),
                entity.getCarrierReference(),
                packageDetails,
                sender,
                recipient,
                entity.getOriginCountryCode(),
                entity.getDestinationCountryCode(),
                entity.getAcceptedAt(),
                entity.getEstimatedDeliveryAt(),
                entity.getStatus(),
                entity.getDeliveredAt(),
                entity.getTrackingEvents().stream()
                        .map(this::toDomainTrackingEvent)
                        .toList()
        );
    }

    private void synchronizeAddresses(
            Shipment shipment,
            ShipmentEntity entity
    ) {
        Map<ShipmentAddressRole, ShipmentAddressEntity> existing =
                entity.getAddresses().stream()
                        .collect(Collectors.toMap(
                                ShipmentAddressEntity::getRole,
                                Function.identity()
                        ));

        Set<ShipmentAddressRole> currentRoles = new HashSet<>();

        for (ShipmentAddress address : new ShipmentAddress[]{
                shipment.getSender(),
                shipment.getRecipient()
        }) {
            currentRoles.add(address.role());

            ShipmentAddressEntity addressEntity = existing.get(address.role());

            if (addressEntity == null) {
                addressEntity = new ShipmentAddressEntity();
                addressEntity.setId(UUID.randomUUID());
                entity.addAddress(addressEntity);
            }

            updateAddress(address, addressEntity);
        }

        entity.getAddresses().removeIf(
                address -> !currentRoles.contains(address.getRole())
        );
    }

    private void synchronizeTrackingEvents(
            Shipment shipment,
            ShipmentEntity entity
    ) {
        Map<UUID, TrackingEventEntity> existing =
                entity.getTrackingEvents().stream()
                        .collect(Collectors.toMap(
                                TrackingEventEntity::getId,
                                Function.identity()
                        ));

        Set<UUID> currentIds = new HashSet<>();

        for (TrackingEvent event : shipment.getTrackingEvents()) {
            currentIds.add(event.id());

            TrackingEventEntity eventEntity = existing.get(event.id());

            if (eventEntity == null) {
                eventEntity = new TrackingEventEntity();
                eventEntity.setId(event.id());
                entity.addTrackingEvent(eventEntity);
            }

            updateTrackingEvent(event, eventEntity);
        }

        entity.getTrackingEvents().removeIf(
                event -> !currentIds.contains(event.getId())
        );
    }

    private void updateAddress(
            ShipmentAddress address,
            ShipmentAddressEntity entity
    ) {
        entity.setRole(address.role());
        entity.setFullName(address.fullName());
        entity.setPhoneNumber(address.phoneNumber());
        entity.setAddressLine1(address.addressLine1());
        entity.setAddressLine2(address.addressLine2());
        entity.setCity(address.city());
        entity.setRegion(address.region());
        entity.setPostalCode(address.postalCode());
        entity.setCountryCode(address.countryCode());
    }

    private void updateTrackingEvent(
            TrackingEvent event,
            TrackingEventEntity entity
    ) {
        entity.setEventType(event.eventType());
        entity.setDescription(event.description());
        entity.setLocation(event.location());
        entity.setCountryCode(event.countryCode());
        entity.setSource(event.source());
        entity.setExternalEventId(event.externalEventId());
        entity.setOccurredAt(event.occurredAt());
        entity.setRecordedAt(event.recordedAt());
    }

    private ShipmentAddress toDomainAddress(ShipmentAddressEntity entity) {
        return new ShipmentAddress(
                entity.getRole(),
                entity.getFullName(),
                entity.getPhoneNumber(),
                entity.getAddressLine1(),
                entity.getAddressLine2(),
                entity.getCity(),
                entity.getRegion(),
                entity.getPostalCode(),
                entity.getCountryCode()
        );
    }

    private TrackingEvent toDomainTrackingEvent(TrackingEventEntity entity) {
        return new TrackingEvent(
                entity.getId(),
                entity.getEventType(),
                entity.getDescription(),
                entity.getLocation(),
                entity.getCountryCode(),
                entity.getSource(),
                entity.getExternalEventId(),
                entity.getOccurredAt(),
                entity.getRecordedAt()
        );
    }
}
