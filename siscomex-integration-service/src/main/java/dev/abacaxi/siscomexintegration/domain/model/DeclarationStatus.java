package dev.abacaxi.siscomexintegration.domain.model;

public enum DeclarationStatus {

    REGISTERED,
    PROCESSING,
    UNDER_REVIEW,
    CLEARED,
    REJECTED,
    CANCELLED;

    public boolean isTerminal() {
        return switch (this) {
            case CLEARED, REJECTED, CANCELLED -> true;
            default -> false;
        };
    }

}
