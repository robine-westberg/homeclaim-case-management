CREATE SEQUENCE claim_diary_number_seq MAXVALUE 999999;

CREATE TABLE claim (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    diary_number   VARCHAR(14)    NOT NULL UNIQUE CHECK (diary_number ~ '^LF-[0-9]{4}-[0-9]{6}$'),
    policy_id      BIGINT         NOT NULL REFERENCES policy (id),
    damage_type    VARCHAR(20)    NOT NULL CHECK (damage_type IN
        ('WATER_DAMAGE', 'BURGLARY', 'FIRE', 'STORM', 'THEFT_AWAY', 'GLASS')),
    damage_date    DATE           NOT NULL,
    description    TEXT           NOT NULL,
    claimed_amount NUMERIC(12, 2) NOT NULL CHECK (claimed_amount > 0),
    status         VARCHAR(30)    NOT NULL CHECK (status IN
        ('RECEIVED', 'UNDER_REVIEW', 'AWAITING_INFO', 'DECIDED_APPROVED', 'DECIDED_PARTIAL',
         'DECIDED_REJECTED', 'RECONSIDERATION_REQUESTED', 'PAID', 'CLOSED',
         'CLOSED_NO_RESPONSE', 'WITHDRAWN')),
    handler_id     BIGINT         REFERENCES user_account (id),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    info_due_at    TIMESTAMPTZ,
    version        BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT claim_awaiting_info_has_deadline CHECK (status <> 'AWAITING_INFO' OR info_due_at IS NOT NULL)
);

CREATE INDEX claim_policy_idx ON claim (policy_id);
CREATE INDEX claim_handler_idx ON claim (handler_id);
CREATE INDEX claim_status_due_idx ON claim (status, info_due_at);

CREATE TABLE document (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_id     BIGINT       NOT NULL REFERENCES claim (id),
    file_name    VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    storage_path VARCHAR(500) NOT NULL UNIQUE,
    uploaded_by  BIGINT       NOT NULL REFERENCES user_account (id),
    uploaded_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX document_claim_idx ON document (claim_id);
