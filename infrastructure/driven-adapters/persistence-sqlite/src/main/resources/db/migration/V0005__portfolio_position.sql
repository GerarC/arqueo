-- Positions held at the date of a portfolio snapshot: cash accounts, shares and fund holdings. Extracted facts
-- (insert-only), with the same sync columns as every table (ADR 0005). Amounts are decimal text, like the others;
-- unit_price is an amount whose currency is the row currency.

CREATE TABLE portfolio_position (
    id TEXT PRIMARY KEY,
    statement_id TEXT NOT NULL REFERENCES statement (id),
    ordinal INTEGER NOT NULL,
    kind TEXT NOT NULL CHECK (kind IN ('CASH_ACCOUNT', 'EQUITY', 'FUND')),
    label TEXT NOT NULL,
    quantity TEXT,
    unit_price TEXT,
    acquired_on TEXT,
    amount TEXT NOT NULL,
    currency TEXT NOT NULL CHECK (length(currency) = 3),
    page INTEGER NOT NULL,
    line INTEGER NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (statement_id, ordinal)
);

CREATE INDEX ix_portfolio_position_statement ON portfolio_position (statement_id);
