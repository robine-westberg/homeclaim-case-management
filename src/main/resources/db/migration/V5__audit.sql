CREATE TABLE claim_event (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_id      BIGINT      NOT NULL REFERENCES claim (id),
    occurred_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    actor_type    VARCHAR(10) NOT NULL CHECK (actor_type IN ('USER', 'SYSTEM')),
    actor_user_id BIGINT      REFERENCES user_account (id),
    event_type    VARCHAR(50) NOT NULL,
    from_status   VARCHAR(30),
    to_status     VARCHAR(30),
    note          TEXT,
    CONSTRAINT claim_event_actor_consistent CHECK ((actor_type = 'USER') = (actor_user_id IS NOT NULL))
);

CREATE INDEX claim_event_claim_idx ON claim_event (claim_id, occurred_at);

CREATE TABLE access_log (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    occurred_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    user_id     BIGINT       NOT NULL REFERENCES user_account (id),
    resource    VARCHAR(200) NOT NULL,
    action      VARCHAR(50)  NOT NULL
);

CREATE FUNCTION reject_log_modification() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'table % is append-only', TG_TABLE_NAME;
END;
$$;

CREATE TRIGGER claim_event_append_only BEFORE UPDATE OR DELETE ON claim_event
    FOR EACH ROW EXECUTE FUNCTION reject_log_modification();
CREATE TRIGGER claim_event_no_truncate BEFORE TRUNCATE ON claim_event
    FOR EACH STATEMENT EXECUTE FUNCTION reject_log_modification();
CREATE TRIGGER access_log_append_only BEFORE UPDATE OR DELETE ON access_log
    FOR EACH ROW EXECUTE FUNCTION reject_log_modification();
CREATE TRIGGER access_log_no_truncate BEFORE TRUNCATE ON access_log
    FOR EACH STATEMENT EXECUTE FUNCTION reject_log_modification();
