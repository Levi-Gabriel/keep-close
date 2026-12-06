CREATE TABLE account (
    account_id      UUID PRIMARY KEY DEFAULT uuidv7(),
    name            VARCHAR(100)  NOT NULL,
    type            VARCHAR(20)   NOT NULL
        CHECK (type IN ('CHECKING', 'SAVINGS', 'CREDIT_CARD', 'CASH', 'INVESTMENT')),
    initial_balance NUMERIC(14,2) NOT NULL DEFAULT 0
);
