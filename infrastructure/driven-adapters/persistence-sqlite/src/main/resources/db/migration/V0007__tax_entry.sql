-- Figures the user types for the tax report because no statement holds them (property, a vehicle, a loan).
-- User-editable, so versioned and soft-deletable like every editable row (ADR 0005). The block is free text
-- so that later phases can add blocks without a migration. The reference is a note about the supporting
-- document, never a file path.

CREATE TABLE tax_entry (
    id TEXT PRIMARY KEY,
    year INTEGER NOT NULL,
    block TEXT NOT NULL,
    concept TEXT NOT NULL CHECK (length(concept) BETWEEN 1 AND 120),
    amount TEXT NOT NULL,
    currency TEXT NOT NULL CHECK (length(currency) = 3),
    reference TEXT NOT NULL CHECK (length(reference) <= 120),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE INDEX idx_tax_entry_year ON tax_entry (year);
