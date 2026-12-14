CREATE TABLE customs.outbox_events
(
    id           UUID         NOT NULL,
    aggregate_id UUID         NOT NULL,
    topic        VARCHAR(200) NOT NULL,
    message_key  VARCHAR(200) NOT NULL,
    payload      TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    published_at TIMESTAMPTZ,

    CONSTRAINT pk_outbox_events PRIMARY KEY (id)
);

CREATE INDEX idx_outbox_events_pending
    ON customs.outbox_events (created_at)
    WHERE published_at IS NULL;
