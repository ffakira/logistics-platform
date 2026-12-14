package dev.abacaxi.importmanagement.application.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.abacaxi.importmanagement.application.event.CustomsDeclarationStatusChanged;
import dev.abacaxi.importmanagement.application.port.ShipmentCustomsDeclarationRepository;
import dev.abacaxi.importmanagement.application.port.ShipmentRepository;
import dev.abacaxi.importmanagement.domain.model.Shipment;
import dev.abacaxi.importmanagement.domain.model.ShipmentAddress;
import dev.abacaxi.importmanagement.domain.model.ShipmentAddressRole;
import dev.abacaxi.importmanagement.domain.model.PackageDetails;
import dev.abacaxi.importmanagement.domain.model.ShipmentCustomsDeclaration;

class ProcessCustomsDeclarationStatusChangedServiceTest {

    private final ShipmentRepository shipmentRepository =
            mock(ShipmentRepository.class);

    private final ShipmentCustomsDeclarationRepository associationRepository =
            mock(ShipmentCustomsDeclarationRepository.class);

    private final ProcessCustomsDeclarationStatusChangedService service =
            new ProcessCustomsDeclarationStatusChangedService(
                    shipmentRepository,
                    associationRepository
            );

    private final UUID shipmentId = UUID.randomUUID();
    private final UUID declarationId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();

    private Shipment shipment;

    @BeforeEach
    void setUp() {
        shipment = Shipment.accept(
                "TRK-123456",
                UUID.randomUUID(),
                "CARRIER-789",
                new PackageDetails(
                        "Electronics",
                        new java.math.BigDecimal("2.500"),
                        new java.math.BigDecimal("30.00"),
                        new java.math.BigDecimal("20.00"),
                        new java.math.BigDecimal("15.00")
                ),
                new ShipmentAddress(
                        ShipmentAddressRole.SENDER,
                        "Sender Example",
                        null,
                        "123 Example Street",
                        null,
                        "São Paulo",
                        "SP",
                        "01000-000",
                        "BR"
                ),
                new ShipmentAddress(
                        ShipmentAddressRole.RECIPIENT,
                        "Recipient Example",
                        null,
                        "456 Example Avenue",
                        null,
                        "Berlin",
                        null,
                        "10115",
                        "DE"
                ),
                "BR",
                "DE",
                Instant.parse("2026-12-11T10:00:00Z"),
                null
        );

        when(associationRepository.findByDeclarationId(declarationId))
                .thenReturn(List.of(new ShipmentCustomsDeclaration(
                        UUID.randomUUID(),
                        shipmentId,
                        declarationId,
                        "DUIMP",
                        "TEST-DUIMP-001",
                        Instant.parse("2026-12-11T10:00:00Z")
                )));

        when(shipmentRepository.findById(shipmentId))
                .thenReturn(Optional.of(shipment));
    }

    @Test
    void shouldIgnoreDuplicateCustomsDeclarationStatusChangedEvent() {
        CustomsDeclarationStatusChanged event = createEvent(eventId);

        assertEquals(1, service.execute(event));
        assertEquals(0, service.execute(event));

        verify(shipmentRepository, times(1)).save(shipment);
        verify(shipmentRepository, times(2)).findById(shipmentId);
    }

    @Test
    void shouldProcessDifferentCustomsDeclarationEventsIndependently() {
        CustomsDeclarationStatusChanged firstEvent = createEvent(eventId);
        CustomsDeclarationStatusChanged secondEvent =
                createEvent(UUID.randomUUID());

        assertEquals(1, service.execute(firstEvent));
        assertEquals(1, service.execute(secondEvent));

        verify(shipmentRepository, times(2)).save(shipment);
    }

    private CustomsDeclarationStatusChanged createEvent(UUID id) {
        return new CustomsDeclarationStatusChanged(
                id,
                declarationId,
                "TEST-DUIMP-001",
                "DUIMP",
                "REGISTERED",
                "PROCESSING",
                "REGISTRADA_AGUARDANDO_CANAL",
                "0000",
                "2026-12-13T14:00:00Z",
                Instant.parse("2026-12-13T14:01:00Z")
        );
    }
}
