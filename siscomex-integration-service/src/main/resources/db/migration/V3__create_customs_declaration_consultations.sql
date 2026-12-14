CREATE TABLE customs.customs_declaration_consultations
(
    id                  UUID         NOT NULL,
    declaration_id      UUID         NOT NULL,
    declaration_version VARCHAR(30)  NOT NULL,
    response_payload    TEXT         NOT NULL,
    consulted_at        TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_customs_declaration_consultations
        PRIMARY KEY (id),

    CONSTRAINT fk_customs_declaration_consultations_declaration
        FOREIGN KEY (declaration_id)
        REFERENCES customs.customs_declarations (id)
        ON DELETE RESTRICT
);

CREATE INDEX idx_customs_declaration_consultations_history
    ON customs.customs_declaration_consultations
        (declaration_id, consulted_at DESC);
