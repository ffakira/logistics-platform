CREATE TABLE customs.siscomex_webhook_notifications
(
    id          UUID         NOT NULL,
    event_type  VARCHAR(100) NOT NULL,
    event_hash  VARCHAR(64)  NOT NULL,
    payload     TEXT         NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    received_at TIMESTAMPTZ  NOT NULL,
    processed_at TIMESTAMPTZ,

    CONSTRAINT pk_siscomex_webhook_notifications
        PRIMARY KEY (id),

    CONSTRAINT uq_siscomex_webhook_notifications_event_hash
        UNIQUE (event_hash),

    CONSTRAINT chk_siscomex_webhook_notifications_status
        CHECK (status IN ('RECEIVED', 'PROCESSED'))
);

CREATE INDEX idx_siscomex_webhook_notifications_pending
    ON customs.siscomex_webhook_notifications (received_at)
    WHERE processed_at IS NULL;
