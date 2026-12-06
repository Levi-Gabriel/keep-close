-- =====================================================================
-- Finance app schema (PostgreSQL)
-- Based on the ER diagram: Account, Category, Transaction, Budget,
-- CategoryRule.
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- Account
-- "balance" is a derived attribute (dashed circle in the diagram), so
-- it is NOT a column: see the account_balance view at the end of the file.
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- Category
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- Transaction
-- Records (N:1, total participation): every transaction belongs to an
--   account, so account_id is NOT NULL.
-- Classifies (N:1, partial participation): the category is optional,
--   so category_id accepts NULL (e.g., an imported entry that has not
--   been categorized yet).
-- amount is signed: positive = inflow, negative = outflow.
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- Budget
-- Limits (N:1, total participation): every budget belongs to a
--   category. One budget per category per month.
-- reference_month always stores the 1st day of the month
--   (e.g., 2026-12-01).
-- ---------------------------------------------------------------------


-- ---------------------------------------------------------------------
-- CategoryRule
-- Defines (N:1, total participation): every rule belongs to a
--   category. Used to automatically categorize transactions based on
--   a keyword in the description.
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- View: account balance (derived attribute)
-- balance = initial_balance + sum of the account's transactions
-- ---------------------------------------------------------------------
