CREATE TABLE policy (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    policy_number VARCHAR(20)    NOT NULL UNIQUE,
    customer_id   BIGINT         NOT NULL REFERENCES customer (id),
    valid_from    DATE           NOT NULL,
    valid_to      DATE           NOT NULL,
    deductible    NUMERIC(12, 2) NOT NULL DEFAULT 1500 CHECK (deductible >= 0),
    CONSTRAINT policy_period_valid CHECK (valid_to >= valid_from)
);

CREATE INDEX policy_customer_idx ON policy (customer_id);

CREATE TABLE policy_coverage (
    policy_id      BIGINT         NOT NULL REFERENCES policy (id),
    damage_type    VARCHAR(20)    NOT NULL CHECK (damage_type IN
        ('WATER_DAMAGE', 'BURGLARY', 'FIRE', 'STORM', 'THEFT_AWAY', 'GLASS')),
    insured_amount NUMERIC(12, 2) NOT NULL CHECK (insured_amount > 0),
    PRIMARY KEY (policy_id, damage_type)
);
