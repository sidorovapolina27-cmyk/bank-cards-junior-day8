
CREATE TABLE card_billings (
                               id         BIGSERIAL      PRIMARY KEY,
                               card_id    BIGINT,
                               billing_id VARCHAR(64)    NOT NULL,
                               amount     NUMERIC(12, 2),
                               status     VARCHAR(20)    NOT NULL,
                               reason     VARCHAR(200),
                               occurred_at TIMESTAMP     NOT NULL,
                               CONSTRAINT uq_card_billings_billing_id UNIQUE (billing_id)
);

CREATE INDEX idx_card_billings_card_id ON card_billings (card_id);
