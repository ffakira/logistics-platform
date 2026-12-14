CREATE TABLE shipment_customs_declarations (
    id UUID PRIMARY KEY,

    shipment_id UUID NOT NULL
        REFERENCES shipments (id)
        ON DELETE RESTRICT,

    -- Reference to the ID owned by custom-services.
    -- Deliberately no cross-service foreign key.
    declaration_id UUID NOT NULL,

    declaration_type VARCHAR(20) NOT NULL
        CHECK (declaration_type IN ('DUIMP', 'DU_E')),

    declaration_number VARCHAR(50) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_shipment_customs_declaration
        UNIQUE (shipment_id, declaration_type, declaration_number)
);

CREATE INDEX idx_shipment_customs_declaration_lookup
    ON shipment_customs_declarations (
        declaration_type,
        declaration_number
    );

-- Customs notifications must be identifiable as a tracking source.
ALTER TABLE tracking_events
    DROP CONSTRAINT tracking_events_source_check;

ALTER TABLE tracking_events
    ADD CONSTRAINT ck_tracking_events_source
    CHECK (source IN ('CARRIER', 'INTERNAL', 'SYSTEM', 'CUSTOMS'));
