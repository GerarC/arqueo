-- Arqueo initial schema. Ids are UUID text, dates are ISO text, instants are ISO-8601 UTC text,
-- money is amount text (exact scale) plus a 3-letter currency. Entity tables carry the sync columns.
-- Never stored: extracted words, full account numbers, names, addresses, ID numbers, file names or paths.

CREATE TABLE document (
    id TEXT PRIMARY KEY,
    sha256 TEXT NOT NULL UNIQUE CHECK (length(sha256) = 64),
    status TEXT NOT NULL CHECK (status IN ('IMPORTED', 'FAILED', 'UNSUPPORTED')),
    parser_id TEXT,
    attempts INTEGER NOT NULL DEFAULT 1 CHECK (attempts >= 1),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE TABLE document_issue (
    id TEXT PRIMARY KEY,
    document_id TEXT NOT NULL REFERENCES document (id),
    severity TEXT NOT NULL CHECK (severity IN ('ERROR', 'WARNING')),
    code TEXT NOT NULL,
    ordinal INTEGER NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE INDEX idx_document_issue_document ON document_issue (document_id);

CREATE TABLE document_issue_param (
    issue_id TEXT NOT NULL REFERENCES document_issue (id),
    key TEXT NOT NULL,
    value TEXT NOT NULL,
    PRIMARY KEY (issue_id, key)
);

CREATE TABLE account (
    id TEXT PRIMARY KEY,
    institution_code TEXT NOT NULL,
    kind TEXT NOT NULL,
    last4 TEXT NOT NULL CHECK (length(last4) <= 4),
    number_hash TEXT NOT NULL CHECK (length(number_hash) = 64),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (institution_code, kind, number_hash)
);

CREATE TABLE statement (
    id TEXT PRIMARY KEY,
    document_id TEXT NOT NULL REFERENCES document (id),
    ordinal INTEGER NOT NULL,
    account_id TEXT NOT NULL REFERENCES account (id),
    kind TEXT NOT NULL,
    parser_id TEXT NOT NULL,
    period_from TEXT NOT NULL,
    period_to TEXT NOT NULL,
    reconciliation TEXT NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (document_id, ordinal),
    CHECK (period_from <= period_to)
);

CREATE INDEX idx_statement_account_period ON statement (account_id, period_from);

CREATE TABLE statement_figure (
    id TEXT PRIMARY KEY,
    statement_id TEXT NOT NULL REFERENCES statement (id),
    name TEXT NOT NULL,
    amount TEXT NOT NULL,
    currency TEXT NOT NULL CHECK (length(currency) = 3),
    page INTEGER NOT NULL,
    line INTEGER NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (statement_id, name)
);

CREATE TABLE movement (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account (id),
    booking_date TEXT NOT NULL,
    amount TEXT NOT NULL,
    currency TEXT NOT NULL CHECK (length(currency) = 3),
    description_key TEXT NOT NULL,
    occurrence INTEGER NOT NULL CHECK (occurrence >= 1),
    identity_key TEXT NOT NULL,
    type TEXT NOT NULL DEFAULT 'UNCLASSIFIED',
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (account_id, identity_key)
);

CREATE INDEX idx_movement_account_date ON movement (account_id, booking_date);

CREATE TABLE movement_source (
    id TEXT PRIMARY KEY,
    movement_id TEXT NOT NULL REFERENCES movement (id),
    statement_id TEXT NOT NULL REFERENCES statement (id),
    row_ordinal INTEGER NOT NULL,
    page INTEGER NOT NULL,
    line INTEGER NOT NULL,
    description TEXT NOT NULL,
    balance_after TEXT,
    balance_currency TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (statement_id, row_ordinal)
);

CREATE INDEX idx_movement_source_movement ON movement_source (movement_id);

CREATE TABLE outbox (
    id TEXT PRIMARY KEY,
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('UPSERT', 'DELETE')),
    entity_version INTEGER NOT NULL,
    created_at TEXT NOT NULL,
    sent_at TEXT
);

CREATE INDEX idx_outbox_sent_at ON outbox (sent_at);
