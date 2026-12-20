CREATE SCHEMA IF NOT EXISTS import_management;

CREATE TABLE import_management.import_operations (
    id UUID PRIMARY KEY,
    mode VARCHAR(30) NOT NULL,
    declaration_number VARCHAR(100),
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    original_filename VARCHAR(255),
    content_type VARCHAR(150),
    spreadsheet_size_bytes BIGINT,
    spreadsheet_sha256 VARCHAR(64),
    spreadsheet_storage_key VARCHAR(500),
    spreadsheet_uploaded_at TIMESTAMPTZ,

    total_items INTEGER NOT NULL DEFAULT 0,
    valid_items INTEGER NOT NULL DEFAULT 0,
    invalid_items INTEGER NOT NULL DEFAULT 0,
    registered_items INTEGER NOT NULL DEFAULT 0,
    registration_failed_items INTEGER NOT NULL DEFAULT 0,

    validation_completed_at TIMESTAMPTZ,
    registration_started_at TIMESTAMPTZ,
    registration_completed_at TIMESTAMPTZ,
    failed_at TIMESTAMPTZ,
    failure_reason TEXT,

    CONSTRAINT ck_import_operations_mode
        CHECK (mode IN ('NEW_DUIMP', 'EXISTING_DUIMP')),

    CONSTRAINT ck_import_operations_status
        CHECK (status IN (
            'DRAFT', 'SPREADSHEET_ATTACHED', 'VALIDATING',
            'VALIDATION_COMPLETED', 'REGISTRATION_PENDING',
            'REGISTRATION_IN_PROGRESS', 'COMPLETED',
            'COMPLETED_WITH_ERRORS', 'FAILED', 'CANCELLED'
        )),

    CONSTRAINT ck_import_operations_counts
        CHECK (
            total_items >= 0
            AND valid_items >= 0
            AND invalid_items >= 0
            AND registered_items >= 0
            AND registration_failed_items >= 0
        )
);

CREATE INDEX idx_import_operations_declaration
    ON import_management.import_operations (declaration_number);

CREATE INDEX idx_import_operations_status_created
    ON import_management.import_operations (status, created_at DESC);


CREATE TABLE import_management.import_items (
    id UUID PRIMARY KEY,
    operation_id UUID NOT NULL,
    source_row_number INTEGER NOT NULL,
    source_data JSONB NOT NULL,
    status VARCHAR(30) NOT NULL,
    validation_errors JSONB NOT NULL DEFAULT '[]'::jsonb,
    registration_error JSONB,

    CONSTRAINT fk_import_items_operation
        FOREIGN KEY (operation_id)
        REFERENCES import_management.import_operations (id)
        ON DELETE CASCADE,

    CONSTRAINT uk_import_items_operation_row
        UNIQUE (operation_id, source_row_number),

    CONSTRAINT ck_import_items_source_row
        CHECK (source_row_number > 0),

    CONSTRAINT ck_import_items_status
        CHECK (status IN (
            'RECEIVED', 'VALID', 'INVALID',
            'REGISTERING', 'REGISTERED', 'REGISTRATION_FAILED'
        ))
);

CREATE INDEX idx_import_items_operation_status
    ON import_management.import_items (operation_id, status);


CREATE TABLE import_management.duimp_diagnostic_snapshots (
    id UUID PRIMARY KEY,
    operation_id UUID NOT NULL,
    declaration_number VARCHAR(100) NOT NULL,
    declaration_version VARCHAR(30) NOT NULL,
    response_payload JSONB NOT NULL,
    fetched_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_duimp_diagnostic_snapshots_operation
        FOREIGN KEY (operation_id)
        REFERENCES import_management.import_operations (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_duimp_diagnostic_snapshots_operation_fetched
    ON import_management.duimp_diagnostic_snapshots
        (operation_id, fetched_at DESC);


CREATE TABLE import_management.duimp_diagnostic_entries (
    id UUID PRIMARY KEY,
    snapshot_id UUID NOT NULL,
    item_number VARCHAR(100),
    severity VARCHAR(50),
    diagnostic_code VARCHAR(100),
    description TEXT,
    source_system VARCHAR(150),
    processing_status VARCHAR(100),
    detail_url TEXT,
    raw_entry JSONB NOT NULL,

    CONSTRAINT fk_duimp_diagnostic_entries_snapshot
        FOREIGN KEY (snapshot_id)
        REFERENCES import_management.duimp_diagnostic_snapshots (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_duimp_diagnostic_entries_snapshot
    ON import_management.duimp_diagnostic_entries (snapshot_id);

CREATE INDEX idx_duimp_diagnostic_entries_item
    ON import_management.duimp_diagnostic_entries (item_number);
