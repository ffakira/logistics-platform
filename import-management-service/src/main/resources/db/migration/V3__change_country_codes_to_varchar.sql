ALTER TABLE shipments
    ALTER COLUMN origin_country_code TYPE VARCHAR(2),
    ALTER COLUMN destination_country_code TYPE VARCHAR(2);

ALTER TABLE shipment_addresses
    ALTER COLUMN country_code TYPE VARCHAR(2);

ALTER TABLE tracking_events
    ALTER COLUMN country_code TYPE VARCHAR(2);
