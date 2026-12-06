CREATE TABLE transactions (
    transaction_id   UUID PRIMARY KEY DEFAULT uuidv7(),
    description      VARCHAR(255)  NOT NULL,
    amount           NUMERIC(14,2) NOT NULL CHECK (amount <> 0),
    transaction_date DATE          NOT NULL,
    account_id       UUID        NOT NULL
       REFERENCES account (account_id) ON DELETE RESTRICT,
    category_id      UUID
       REFERENCES category (category_id) ON DELETE SET NULL
);

CREATE INDEX idx_transactions_account  ON transactions (account_id);
CREATE INDEX idx_transactions_category ON transactions (category_id);
CREATE INDEX idx_transactions_date     ON transactions (transaction_date);
