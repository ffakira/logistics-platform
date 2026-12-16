package dev.abacaxi.siscomexintegration.domain.model;

import dev.abacaxi.siscomexintegration.domain.exception.InvalidDeclarationTransitionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomsDeclarationTest {

    @Test
    void shouldRegisterDeclaration() {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DUIMP,
                "1234567890"
        );

        assertNotNull(declaration.getId());
        assertEquals(DeclarationType.DUIMP, declaration.getType());
        assertEquals("1234567890", declaration.getDeclarationNumber());
        assertEquals(DeclarationStatus.REGISTERED, declaration.getStatus());
        assertNotNull(declaration.getCreatedAt());
        assertNotNull(declaration.getUpdatedAt());
    }

    @Test
    void shouldNormalizeDeclarationNumber() {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DU_E,
                "  1234567890  "
        );

        assertEquals("1234567890", declaration.getDeclarationNumber());
    }

    @Test
    void shouldRejectBlankDeclarationNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> CustomsDeclaration.register(DeclarationType.DUIMP, "   ")
        );
    }

    @Test
    void shouldTransitionFromRegisteredToProcessing() {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DUIMP,
                "1234567890"
        );

        declaration.updateStatus(DeclarationStatus.PROCESSING);

        assertEquals(DeclarationStatus.PROCESSING, declaration.getStatus());
    }

    @Test
    void shouldAllowTransitionFromUnderReviewBackToProcessing() {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DUIMP,
                "1234567890"
        );

        declaration.updateStatus(DeclarationStatus.UNDER_REVIEW);
        declaration.updateStatus(DeclarationStatus.PROCESSING);

        assertEquals(DeclarationStatus.PROCESSING, declaration.getStatus());
    }

    @Test
    void shouldRejectTransitionFromClearedToProcessing() {
        CustomsDeclaration declaration = CustomsDeclaration.register(
                DeclarationType.DUIMP,
                "1234567890"
        );

        declaration.updateStatus(DeclarationStatus.CLEARED);

        DeclarationStatus originalStatus = declaration.getStatus();
        var originalUpdatedAt = declaration.getUpdatedAt();

        assertThrows(
                InvalidDeclarationTransitionException.class,
                () -> declaration.updateStatus(DeclarationStatus.PROCESSING)
        );

        assertEquals(originalStatus, declaration.getStatus());
        assertEquals(originalUpdatedAt, declaration.getUpdatedAt());
    }

    @Test
    void shouldIdentifyTerminalStatuses() {
        assertTrue(DeclarationStatus.CLEARED.isTerminal());
        assertTrue(DeclarationStatus.REJECTED.isTerminal());
        assertTrue(DeclarationStatus.CANCELLED.isTerminal());
    }

}
