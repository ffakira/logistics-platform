CREATE TABLE carriers (
    id UUID PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shipments (
    id UUID PRIMARY KEY,
    tracking_number VARCHAR(50) NOT NULL UNIQUE,

    carrier_id UUID NOT NULL
        REFERENCES carriers (id),

    carrier_reference VARCHAR(100),

    status VARCHAR(30) NOT NULL
        CHECK (status IN (
            'ACCEPTED',
            'IN_TRANSIT',
            'CUSTOMS_CLEARANCE',
            'OUT_FOR_DELIVERY',
            'DELIVERED',
            'EXCEPTION',
            'DELIVERY_FAILED',
            'RETURN_TO_SENDER'
        )),

    description VARCHAR(500) NOT NULL,

    weight_kg NUMERIC(12, 3) NOT NULL
        CHECK (weight_kg > 0),

    length_cm NUMERIC(10, 2) NOT NULL
        CHECK (length_cm > 0),

    width_cm NUMERIC(10, 2) NOT NULL
        CHECK (width_cm > 0),

    height_cm NUMERIC(10, 2) NOT NULL
        CHECK (height_cm > 0),

    origin_country_code CHAR(2) NOT NULL,
    destination_country_code CHAR(2) NOT NULL,

    accepted_at TIMESTAMPTZ NOT NULL,
    estimated_delivery_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_shipment_carrier_reference
        UNIQUE (carrier_id, carrier_reference),

    CONSTRAINT ck_shipment_countries_differ
        CHECK (origin_country_code <> destination_country_code),

    CONSTRAINT ck_shipment_delivery_date
        CHECK (
            delivered_at IS NULL
            OR delivered_at >= accepted_at
        )
);

CREATE TABLE shipment_addresses (
    id UUID PRIMARY KEY,

    shipment_id UUID NOT NULL
        REFERENCES shipments (id)
        ON DELETE RESTRICT,

    role VARCHAR(20) NOT NULL
        CHECK (role IN ('SENDER', 'RECIPIENT')),

    full_name VARCHAR(150) NOT NULL,
    phone_number VARCHAR(30),

    address_line_1 VARCHAR(200) NOT NULL,
    address_line_2 VARCHAR(200),

    city VARCHAR(100) NOT NULL,
    region VARCHAR(100),
    postal_code VARCHAR(30),
    country_code CHAR(2) NOT NULL,

    CONSTRAINT uq_shipment_address_role
        UNIQUE (shipment_id, role)
);

CREATE TABLE tracking_events (
    id UUID PRIMARY KEY,

    shipment_id UUID NOT NULL
        REFERENCES shipments (id)
        ON DELETE RESTRICT,

    event_type VARCHAR(30) NOT NULL
        CHECK (event_type IN (
            'ACCEPTED',
            'IN_TRANSIT',
            'CUSTOMS_CLEARANCE',
            'OUT_FOR_DELIVERY',
            'DELIVERED',
            'EXCEPTION',
            'DELIVERY_FAILED',
            'RETURN_TO_SENDER'
        )),

    description VARCHAR(500) NOT NULL,

    location VARCHAR(200),
    country_code CHAR(2),

    source VARCHAR(20) NOT NULL
        CHECK (source IN ('CARRIER', 'INTERNAL', 'SYSTEM')),

    external_event_id VARCHAR(150),

    occurred_at TIMESTAMPTZ NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_tracking_external_event
        UNIQUE (shipment_id, source, external_event_id)
);

CREATE INDEX idx_shipments_carrier_id
    ON shipments (carrier_id);

CREATE INDEX idx_shipments_status
    ON shipments (status);

CREATE INDEX idx_tracking_events_shipment_occurred
    ON tracking_events (shipment_id, occurred_at DESC);
