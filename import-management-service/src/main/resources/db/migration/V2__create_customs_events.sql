CREATE TABLE import_management.customs_events (
    event_id UUID NOT NULL,
    operation_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    declaration_id UUID NOT NULL,
    declaration_number VARCHAR(100) NOT NULL,
    declaration_version VARCHAR(30),
    declaration_status VARCHAR(50),
    occurred_at TIMESTAMPTZ,
    payload JSONB NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_customs_events
        PRIMARY KEY (event_id),

    CONSTRAINT fk_customs_events_operation
        FOREIGN KEY (operation_id)
        REFERENCES import_management.import_operations (id)
);

CREATE INDEX idx_customs_events_operation_received
    ON import_management.customs_events (operation_id, received_at DESC);
