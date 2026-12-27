CREATE TABLE exchange_rates (
                                id             BIGSERIAL     PRIMARY KEY,
                                base_currency  VARCHAR(3)    NOT NULL,
                                quote_currency VARCHAR(3)    NOT NULL,
                                rate           NUMERIC(19,8) NOT NULL,
                                fetched_at     TIMESTAMPTZ   NOT NULL,

                                CONSTRAINT exchange_rates_pair_unique UNIQUE (base_currency, quote_currency),
                                CONSTRAINT exchange_rates_rate_positive CHECK (rate > 0)
);

ALTER TABLE transactions
    ADD COLUMN converted_amount   NUMERIC(19,4),
    ADD COLUMN converted_currency VARCHAR(3),
    ADD COLUMN exchange_rate      NUMERIC(19,8);