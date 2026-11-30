-- Certificates of income and withholdings (form 220) the user imported, kept so the tax report can compare them
-- with the payroll deposits of the statements. Only the printed boxes are stored (as "number=value" pairs), never
-- the file or its text. Importing the same file again retires the old row (soft delete, ADR 0005).

CREATE TABLE income_certificate (
    id TEXT PRIMARY KEY,
    document_sha256 TEXT NOT NULL CHECK (length(document_sha256) = 64),
    year INTEGER NOT NULL,
    period_from TEXT NOT NULL,
    period_to TEXT NOT NULL,
    boxes TEXT NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE INDEX idx_income_certificate_year ON income_certificate (year);
CREATE INDEX idx_income_certificate_hash ON income_certificate (document_sha256);
