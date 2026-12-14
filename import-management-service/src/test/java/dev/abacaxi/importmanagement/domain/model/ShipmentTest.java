package dev.abacaxi.importmanagement.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import dev.abacaxi.importmanagement.domain.exception.InvalidShipmentTransitionException;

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

    @Test
    void shouldRecordCustomsDeclarationStatusChange() {
        Shipment shipment = createShipment();

        boolean recorded = shipment.recordCustomsDeclarationStatusChange(
                "Customs declaration status changed to PROCESSING",
                "customs-event-001",
                Instant.parse("2026-12-13T14:00:00Z")
        );

        assertTrue(recorded);
        assertEquals(2, shipment.getTrackingEvents().size());

        TrackingEvent event = shipment.getTrackingEvents().getLast();

        assertEquals(TrackingEventSource.CUSTOMS, event.source());
        assertEquals("customs-event-001", event.externalEventId());
        assertEquals(
                "Customs declaration status changed to PROCESSING",
                event.description()
        );
    }

    @Test
    void shouldIgnoreDuplicateCustomsDeclarationStatusChange() {
        Shipment shipment = createShipment();

        String externalEventId = "customs-event-001";
        Instant occurredAt = Instant.parse("2026-12-13T14:00:00Z");

        boolean firstAttempt = shipment.recordCustomsDeclarationStatusChange(
                "Customs declaration status changed to PROCESSING",
                externalEventId,
                occurredAt
        );

        boolean secondAttempt = shipment.recordCustomsDeclarationStatusChange(
                "Customs declaration status changed to PROCESSING",
                externalEventId,
                occurredAt
        );

        assertTrue(firstAttempt);
        assertFalse(secondAttempt);
        assertEquals(2, shipment.getTrackingEvents().size());

        long customsEvents = shipment.getTrackingEvents().stream()
                .filter(event -> event.source() == TrackingEventSource.CUSTOMS)
                .count();

        assertEquals(1, customsEvents);
    }

    @Test
    void shouldRecordCustomsEventsWithDifferentExternalEventIds() {
        Shipment shipment = createShipment();

        Instant occurredAt = Instant.parse("2026-12-13T14:00:00Z");

        boolean firstRecorded = shipment.recordCustomsDeclarationStatusChange(
                "Customs declaration status changed to PROCESSING",
                "customs-event-001",
                occurredAt
        );

        boolean secondRecorded = shipment.recordCustomsDeclarationStatusChange(
                "Customs declaration status changed to UNDER_REVIEW",
                "customs-event-002",
                occurredAt.plusSeconds(60)
        );

        assertTrue(firstRecorded);
        assertTrue(secondRecorded);
        assertEquals(3, shipment.getTrackingEvents().size());

        long customsEvents = shipment.getTrackingEvents().stream()
                .filter(event -> event.source() == TrackingEventSource.CUSTOMS)
                .count();

        assertEquals(2, customsEvents);
    }
}
