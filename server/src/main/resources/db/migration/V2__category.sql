CREATE TABLE category (
    category_id UUID PRIMARY KEY DEFAULT uuidv7(),
    name        VARCHAR(100) NOT NULL UNIQUE,
    type        VARCHAR(10)  NOT NULL
        CHECK (type IN ('INCOME', 'EXPENSE'))
);
