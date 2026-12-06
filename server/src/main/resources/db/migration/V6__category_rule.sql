CREATE TABLE category_rule (
    rule_id     UUID PRIMARY KEY DEFAULT uuidv7(),
    keyword     VARCHAR(100) NOT NULL,
    category_id UUID       NOT NULL
        REFERENCES category (category_id) ON DELETE CASCADE
);

-- Prevents the same keyword from pointing to two categories
-- (ambiguity), ignoring upper/lower case.
CREATE UNIQUE INDEX uq_rule_keyword
    ON category_rule (LOWER(keyword));
