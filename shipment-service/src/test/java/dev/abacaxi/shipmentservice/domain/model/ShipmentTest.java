package dev.abacaxi.shipmentservice.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import dev.abacaxi.shipmentservice.domain.exception.InvalidShipmentTransitionException;

class ShipmentTest {

    private final UUID carrierId = UUID.randomUUID();

    @Test
    void shouldCreateShipmentAfterCarrierAcceptance() {
        Shipment shipment = createShipment();

        assertEquals("TRK-123456", shipment.getTrackingNumber());
        assertEquals(carrierId, shipment.getCarrierId());
        assertEquals(ShipmentStatus.ACCEPTED, shipment.getStatus());

        assertEquals("Electronics", shipment.getPackageDetails().description());
        assertEquals(new BigDecimal("2.500"), shipment.getPackageDetails().weightKg());

        assertEquals(ShipmentAddressRole.SENDER, shipment.getSender().role());
        assertEquals(ShipmentAddressRole.RECIPIENT, shipment.getRecipient().role());

        assertEquals("BR", shipment.getOriginCountryCode());
        assertEquals("DE", shipment.getDestinationCountryCode());

        assertEquals(1, shipment.getTrackingEvents().size());

        TrackingEvent firstEvent = shipment.getTrackingEvents().getFirst();

        assertEquals(ShipmentStatus.ACCEPTED, firstEvent.eventType());
        assertEquals(TrackingEventSource.CARRIER, firstEvent.source());
    }

    @Test
    void shouldTransitionShipmentToInTransit() {
        Shipment shipment = createShipment();

        shipment.transitionTo(
                ShipmentStatus.IN_TRANSIT,
                "Package departed distribution centre",
                "São Paulo",
                "BR",
                TrackingEventSource.CARRIER,
                Instant.now()
        );

        assertEquals(ShipmentStatus.IN_TRANSIT, shipment.getStatus());
        assertEquals(2, shipment.getTrackingEvents().size());
    }

    @Test
    void shouldRejectInvalidTransition() {
        Shipment shipment = createShipment();

        assertThrows(
                InvalidShipmentTransitionException.class,
                () -> shipment.transitionTo(
                        ShipmentStatus.DELIVERED,
                        "Package delivered",
                        "Berlin",
                        "DE",
                        TrackingEventSource.CARRIER,
                        Instant.now()
                )
        );

        assertEquals(ShipmentStatus.ACCEPTED, shipment.getStatus());
        assertEquals(1, shipment.getTrackingEvents().size());
    }

    @Test
    void shouldPreventModificationOfTrackingHistory() {
        Shipment shipment = createShipment();

        assertThrows(
                UnsupportedOperationException.class,
                () -> shipment.getTrackingEvents().clear()
        );
    }

    private Shipment createShipment() {
        return Shipment.accept(
                "TRK-123456",
                carrierId,
                "CARRIER-789",
                new PackageDetails(
                        "Electronics",
                        new BigDecimal("2.500"),
                        new BigDecimal("30.00"),
                        new BigDecimal("20.00"),
                        new BigDecimal("15.00")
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
    }
}
