CREATE TABLE transactions (
                              id              BIGSERIAL     PRIMARY KEY,
                              type            VARCHAR(20)   NOT NULL,
                              from_account_id BIGINT        REFERENCES accounts (id),
                              to_account_id   BIGINT        NOT NULL REFERENCES accounts (id),
                              amount          NUMERIC(19,4) NOT NULL,
                              currency        VARCHAR(3)    NOT NULL,
                              description     VARCHAR(140),
                              idempotency_key VARCHAR(64)   UNIQUE,
                              created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),

                              CONSTRAINT transactions_amount_positive CHECK (amount > 0),
                              CONSTRAINT transactions_distinct_accounts
                                  CHECK (from_account_id IS NULL OR from_account_id <> to_account_id)
);

CREATE INDEX idx_transactions_from_account ON transactions (from_account_id, created_at DESC);
CREATE INDEX idx_transactions_to_account ON transactions (to_account_id, created_at DESC);