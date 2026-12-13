ALTER TABLE customs.outbox_events
    ADD COLUMN claim_id UUID,
    ADD COLUMN claimed_until TIMESTAMPTZ;

CREATE INDEX idx_outbox_events_available
    ON customs.outbox_events (created_at)
    WHERE published_at IS NULL;
