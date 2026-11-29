-- Detected internal transfers: two movements of different own accounts. A removed match stays (status REMOVED)
-- so the same pair is never created again. Versioned like every editable row (ADR 0005).

CREATE TABLE transfer_match (
    id TEXT PRIMARY KEY,
    outflow_movement_id TEXT NOT NULL REFERENCES movement (id),
    inflow_movement_id TEXT NOT NULL REFERENCES movement (id),
    rule_code TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('ACTIVE', 'REMOVED')),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    UNIQUE (outflow_movement_id, inflow_movement_id),
    CHECK (outflow_movement_id <> inflow_movement_id)
);

-- A movement is in at most one active match.
CREATE UNIQUE INDEX ux_transfer_match_outflow ON transfer_match (outflow_movement_id) WHERE status = 'ACTIVE';
CREATE UNIQUE INDEX ux_transfer_match_inflow ON transfer_match (inflow_movement_id) WHERE status = 'ACTIVE';
