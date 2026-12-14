package dev.abacaxi.importmanagement.presentation.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dev.abacaxi.importmanagement.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.application.port.ShipmentRepository;
import dev.abacaxi.importmanagement.application.service.AssociateCustomsDeclarationService;
import dev.abacaxi.importmanagement.application.service.RegisterShipmentCommand;
import dev.abacaxi.importmanagement.application.service.RegisterImportManagement;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;
import dev.abacaxi.importmanagement.presentation.http.dto.AssociateCustomsDeclarationRequest;
import dev.abacaxi.importmanagement.presentation.http.dto.RegisterShipmentRequest;
import dev.abacaxi.importmanagement.presentation.http.dto.ShipmentCustomsDeclarationResponse;
import dev.abacaxi.importmanagement.presentation.http.dto.ShipmentResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final RegisterImportManagement registerImportManagement;
    private final ShipmentRepository shipmentRepository;
    private final AssociateCustomsDeclarationService associateCustomsDeclarationService;
    private final ShipmentCustomsDeclarationRepository customsDeclarationRepository;

    public ShipmentController(
            RegisterImportManagement registerImportManagement,
            ShipmentRepository shipmentRepository,
            AssociateCustomsDeclarationService associateCustomsDeclarationService,
            ShipmentCustomsDeclarationRepository customsDeclarationRepository
    ) {
        this.registerImportManagement = registerImportManagement;
        this.shipmentRepository = shipmentRepository;
        this.associateCustomsDeclarationService = associateCustomsDeclarationService;
        this.customsDeclarationRepository = customsDeclarationRepository;
    }

    @PostMapping
    public ResponseEntity<ShipmentResponse> register(
            @Valid @RequestBody RegisterShipmentRequest request
    ) {
        Shipment shipment = registerImportManagement.execute(toCommand(request));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ShipmentResponse.from(shipment));
    }

    @GetMapping("/{trackingNumber}")
    public ShipmentResponse findByTrackingNumber(
            @PathVariable String trackingNumber
    ) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shipment not found"
                ));

        var customsDeclarations = customsDeclarationRepository
                .findByShipmentId(shipment.getId());

        return ShipmentResponse.from(shipment, customsDeclarations);
    }

    @PostMapping("/{trackingNumber}/customs-declarations")
    public ResponseEntity<ShipmentCustomsDeclarationResponse> associateCustomsDeclaration(
            @PathVariable String trackingNumber,
            @Valid @RequestBody AssociateCustomsDeclarationRequest request
    ) {
        ShipmentCustomsDeclaration association =
                associateCustomsDeclarationService.execute(
                        trackingNumber,
                        request.declarationId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ShipmentCustomsDeclarationResponse.from(association));
    }

    private RegisterShipmentCommand toCommand(RegisterShipmentRequest request) {
        return new RegisterShipmentCommand(
                request.trackingNumber(),
                request.carrierId(),
                request.carrierReference(),
                new RegisterShipmentCommand.Package(
                        request.packageDetails().description(),
                        request.packageDetails().weightKg(),
                        request.packageDetails().lengthCm(),
                        request.packageDetails().widthCm(),
                        request.packageDetails().heightCm()
                ),
                toAddress(request.sender()),
                toAddress(request.recipient()),
                request.originCountryCode(),
                request.destinationCountryCode(),
                request.estimatedDeliveryAt()
        );
    }

    private RegisterShipmentCommand.Address toAddress(
            RegisterShipmentRequest.AddressRequest address
    ) {
        return new RegisterShipmentCommand.Address(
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
