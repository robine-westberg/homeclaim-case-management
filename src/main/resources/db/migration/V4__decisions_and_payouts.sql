CREATE TABLE decision (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_id           BIGINT         NOT NULL REFERENCES claim (id),
    outcome            VARCHAR(20)    NOT NULL CHECK (outcome IN ('APPROVED', 'PARTIAL', 'REJECTED')),
    amount             NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    reasoning          TEXT           NOT NULL CHECK (btrim(reasoning) <> ''),
    proposed_amount    NUMERIC(12, 2) CHECK (proposed_amount >= 0),
    deviation_reason   TEXT,
    decided_by         BIGINT         NOT NULL REFERENCES user_account (id),
    decided_at         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    reconsideration_of BIGINT         REFERENCES decision (id),
    CONSTRAINT decision_rejected_has_no_amount CHECK (outcome <> 'REJECTED' OR amount = 0)
);

CREATE INDEX decision_claim_idx ON decision (claim_id);

CREATE TABLE payout (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    decision_id     BIGINT         NOT NULL REFERENCES decision (id),
    amount          NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    idempotency_key VARCHAR(100)   NOT NULL UNIQUE,
    status          VARCHAR(20)    NOT NULL CHECK (status IN
        ('PENDING_APPROVAL', 'PENDING', 'COMPLETED', 'FAILED')),
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    approved_by     BIGINT         REFERENCES user_account (id),
    approved_at     TIMESTAMPTZ,
    CONSTRAINT payout_approval_complete CHECK ((approved_by IS NULL) = (approved_at IS NULL))
);

-- A decision can have only one payout that is in progress or completed.
CREATE UNIQUE INDEX payout_one_live_per_decision ON payout (decision_id) WHERE status <> 'FAILED';
