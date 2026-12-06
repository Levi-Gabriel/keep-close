CREATE VIEW account_balance AS
SELECT
    a.account_id,
    a.name,
    a.type,
    a.initial_balance,
    a.initial_balance + COALESCE(SUM(t.amount), 0) AS balance
FROM account a
         LEFT JOIN "transactions" t ON t.account_id = a.account_id
GROUP BY a.account_id, a.name, a.type, a.initial_balance;