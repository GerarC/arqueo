-- ADR 0032: what a statement prints about a line, and its dates and rates.

CREATE TABLE movement_detail (
    movement_source_id TEXT PRIMARY KEY REFERENCES movement_source (id),
    installment INTEGER,
    installments INTEGER,
    pending_amount TEXT,
    pending_currency TEXT,
    monthly_rate TEXT,
    annual_rate TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE TABLE statement_term (
    statement_id TEXT NOT NULL REFERENCES statement (id),
    kind TEXT NOT NULL,
    detail TEXT NOT NULL,
    value TEXT NOT NULL,
    page INTEGER NOT NULL,
    line INTEGER NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    PRIMARY KEY (statement_id, kind, detail)
);
