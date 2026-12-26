CREATE TABLE customer (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_reference VARCHAR(10)  NOT NULL UNIQUE CHECK (customer_reference ~ '^KND-[0-9]{6}$'),
    full_name          VARCHAR(200) NOT NULL,
    email              VARCHAR(320) NOT NULL,
    status             VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'ANONYMIZED'))
);

CREATE TABLE user_account (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username          VARCHAR(100) NOT NULL UNIQUE,
    password_hash     VARCHAR(100) NOT NULL,
    role              VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'HANDLER', 'MANAGER')),
    customer_id       BIGINT       UNIQUE REFERENCES customer (id),
    handler_reference VARCHAR(7)   UNIQUE CHECK (handler_reference ~ '^HND-[0-9]{3}$'),
    CONSTRAINT user_account_identity_matches_role CHECK (
        (role = 'CUSTOMER' AND customer_id IS NOT NULL AND handler_reference IS NULL)
        OR (role <> 'CUSTOMER' AND customer_id IS NULL AND handler_reference IS NOT NULL)
    )
);
