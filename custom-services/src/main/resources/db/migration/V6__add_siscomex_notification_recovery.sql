ALTER TABLE customs.siscomex_webhook_notifications
    ADD COLUMN dead_lettered_at TIMESTAMPTZ,
    ADD COLUMN failure_reason TEXT,
    ADD COLUMN replay_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN last_replayed_at TIMESTAMPTZ;

ALTER TABLE customs.siscomex_webhook_notifications
    ADD CONSTRAINT chk_siscomex_notification_replay_count
    CHECK (replay_count >= 0);
