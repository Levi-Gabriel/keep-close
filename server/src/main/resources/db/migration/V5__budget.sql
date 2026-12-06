CREATE TABLE budget (
    budget_id       UUID PRIMARY KEY DEFAULT uuidv7(),
    limit_amount    NUMERIC(14,2) NOT NULL CHECK (limit_amount > 0),
    reference_month DATE          NOT NULL
        CHECK (EXTRACT(DAY FROM reference_month) = 1),
    category_id     UUID        NOT NULL
        REFERENCES category (category_id) ON DELETE CASCADE,
        UNIQUE (category_id, reference_month)
);