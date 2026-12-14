-- Monthly spending cap per expense category and currency (editable user data: versioned and soft-deletable).
-- The cap is stored as text like every money value.
CREATE TABLE budget (
    id TEXT PRIMARY KEY,
    category_id TEXT NOT NULL REFERENCES category (id),
    currency TEXT NOT NULL CHECK (length(currency) = 3),
    monthly_cap TEXT NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE UNIQUE INDEX ux_budget_category_currency ON budget (category_id, currency) WHERE deleted_at IS NULL;
