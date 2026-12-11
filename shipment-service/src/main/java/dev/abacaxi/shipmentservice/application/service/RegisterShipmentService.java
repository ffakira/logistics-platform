package dev.abacaxi.shipmentservice.application.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.abacaxi.shipmentservice.application.port.ShipmentRepository;
import dev.abacaxi.shipmentservice.domain.model.PackageDetails;
import dev.abacaxi.shipmentservice.domain.model.Shipment;
import dev.abacaxi.shipmentservice.domain.model.ShipmentAddress;
import dev.abacaxi.shipmentservice.domain.model.ShipmentAddressRole;

@Service
public class RegisterShipmentService {

    private final ShipmentRepository shipmentRepository;

    public RegisterShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional
    public Shipment execute(RegisterShipmentCommand command) {
        if (shipmentRepository.findByTrackingNumber(command.trackingNumber()).isPresent()) {
            throw new ShipmentAlreadyExistsException(command.trackingNumber());
        }

        PackageDetails packageDetails = new PackageDetails(
                command.packageDetails().description(),
                command.packageDetails().weightKg(),
                command.packageDetails().lengthCm(),
                command.packageDetails().widthCm(),
                command.packageDetails().heightCm()
        );

        ShipmentAddress sender = toAddress(
                ShipmentAddressRole.SENDER,
                command.sender()
        );

        ShipmentAddress recipient = toAddress(
                ShipmentAddressRole.RECIPIENT,
                command.recipient()
        );

        Shipment shipment = Shipment.accept(
                command.trackingNumber(),
                command.carrierId(),
                command.carrierReference(),
                packageDetails,
                sender,
                recipient,
                command.originCountryCode(),
                command.destinationCountryCode(),
                Instant.now(),
                command.estimatedDeliveryAt()
        );

        return shipmentRepository.save(shipment);
    }

    private ShipmentAddress toAddress(
            ShipmentAddressRole role,
            RegisterShipmentCommand.Address address
    ) {
        return new ShipmentAddress(
                role,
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
