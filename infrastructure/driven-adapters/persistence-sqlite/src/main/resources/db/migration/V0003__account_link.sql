-- User-editable link from an account to the account it continues (for instance a replaced card).
-- Versioned and soft-deletable like every editable row (ADR 0005); kept apart from the extracted facts.

CREATE TABLE account_link (
    account_id TEXT PRIMARY KEY REFERENCES account (id),
    previous_account_id TEXT NOT NULL REFERENCES account (id),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    CHECK (account_id <> previous_account_id)
);

-- An account is the previous account of at most one other account.
CREATE UNIQUE INDEX ux_account_link_previous ON account_link (previous_account_id) WHERE deleted_at IS NULL;
