-- User-editable name of an account. Versioned and soft-deletable like every editable row (ADR 0005).
-- It is typed by the user and kept apart from the extracted facts in the account table.

CREATE TABLE account_alias (
    account_id TEXT PRIMARY KEY REFERENCES account (id),
    alias TEXT NOT NULL CHECK (length(alias) BETWEEN 1 AND 60),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);
