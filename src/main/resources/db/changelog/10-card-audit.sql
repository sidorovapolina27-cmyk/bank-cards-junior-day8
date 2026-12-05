
CREATE TABLE card_audit (
                            id         BIGSERIAL   PRIMARY KEY,
                            card_id    BIGINT      NOT NULL,
                            old_status VARCHAR(20),
                            new_status VARCHAR(20) NOT NULL,
                            occurred_at TIMESTAMP  NOT NULL
);

CREATE INDEX idx_card_audit_card_id ON card_audit (card_id);
