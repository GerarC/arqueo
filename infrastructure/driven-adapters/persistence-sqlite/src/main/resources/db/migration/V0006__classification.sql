-- Editable classification of movements (ADR 0005): categories, rules and the classification of each movement.
-- Nothing here rewrites the extracted facts: movement.type stays what the parser read and these tables overlay it.
-- Versioned and soft-deletable like every editable row.

-- A predefined category has a translatable key and no name; a category the user created has a name and no key.
CREATE TABLE category (
    id TEXT PRIMARY KEY,
    key TEXT,
    name TEXT,
    kind TEXT NOT NULL CHECK (kind IN ('INCOME', 'EXPENSE', 'NEUTRAL')),
    builtin INTEGER NOT NULL DEFAULT 0 CHECK (builtin IN (0, 1)),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    CHECK ((key IS NOT NULL AND name IS NULL) OR (key IS NULL AND name IS NOT NULL))
);

CREATE UNIQUE INDEX ux_category_key ON category (key) WHERE key IS NOT NULL AND deleted_at IS NULL;

-- The pattern is matched against the normalised description key (accents, case, spaces and punctuation ignored).
CREATE TABLE classification_rule (
    id TEXT PRIMARY KEY,
    priority INTEGER NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 1 CHECK (enabled IN (0, 1)),
    builtin INTEGER NOT NULL DEFAULT 0 CHECK (builtin IN (0, 1)),
    match_mode TEXT NOT NULL CHECK (match_mode IN ('CONTAINS', 'PREFIX', 'REGEX')),
    pattern TEXT NOT NULL,
    account_kind TEXT,
    institution TEXT,
    sign TEXT NOT NULL DEFAULT 'ANY' CHECK (sign IN ('IN', 'OUT', 'ANY')),
    transaction_type TEXT,
    category_id TEXT REFERENCES category (id),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    CHECK (transaction_type IS NOT NULL OR category_id IS NOT NULL)
);

CREATE INDEX idx_classification_rule_priority ON classification_rule (priority);

-- The classification of one movement: MANUAL (set by the user) or RULE (materialised from a rule).
CREATE TABLE movement_classification (
    movement_id TEXT PRIMARY KEY REFERENCES movement (id),
    transaction_type TEXT,
    category_id TEXT REFERENCES category (id),
    origin TEXT NOT NULL CHECK (origin IN ('RULE', 'MANUAL')),
    rule_id TEXT REFERENCES classification_rule (id),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    CHECK (transaction_type IS NOT NULL OR category_id IS NOT NULL)
);
