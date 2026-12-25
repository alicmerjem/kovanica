CREATE TABLE accounts (
                          id             BIGSERIAL     PRIMARY KEY,
                          user_id        BIGINT        NOT NULL REFERENCES users (id),
                          account_number VARCHAR(34)   NOT NULL UNIQUE,
                          currency       VARCHAR(3)    NOT NULL,
                          balance        NUMERIC(19,4) NOT NULL DEFAULT 0,
                          status         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
                          version        BIGINT        NOT NULL DEFAULT 0,
                          created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),

                          CONSTRAINT accounts_balance_non_negative CHECK (balance >= 0)
);

CREATE INDEX idx_accounts_user_id ON accounts (user_id);