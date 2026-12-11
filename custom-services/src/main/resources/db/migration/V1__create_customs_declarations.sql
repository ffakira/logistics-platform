CREATE SCHEMA IF NOT EXISTS customs;

CREATE TABLE customs.customs_declarations
(
    id                  UUID         NOT NULL,
    type                VARCHAR(20)  NOT NULL,
    declaration_number  VARCHAR(100) NOT NULL,
    status              VARCHAR(30)  NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL,
    updated_at          TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_customs_declarations
        PRIMARY KEY (id),

    CONSTRAINT uk_customs_declarations_type_number
        UNIQUE (type, declaration_number),

    CONSTRAINT ck_customs_declarations_type
        CHECK (type IN ('DUIMP', 'DU_E')),

    CONSTRAINT ck_customs_declarations_status
        CHECK (
            status IN (
                'REGISTERED',
                'PROCESSING',
                'UNDER_REVIEW',
                'CLEARED',
                'REJECTED',
                'CANCELLED'
            )
        ),

    CONSTRAINT ck_customs_declarations_number_not_blank
        CHECK (BTRIM(declaration_number) <> '')
);
