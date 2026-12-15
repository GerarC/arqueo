-- What was changed through the data layer (by the application or by a plugin), so it can be listed and undone.
-- Only editable fields are kept, as text (never text of the documents). The change log is not the sync outbox.
CREATE TABLE change_log (
    id TEXT PRIMARY KEY,
    at TEXT NOT NULL,
    actor TEXT NOT NULL,
    entity TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('CREATE', 'UPDATE')),
    before_values TEXT NOT NULL,
    after_values TEXT NOT NULL,
    undone_at TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE INDEX idx_change_log_actor ON change_log (actor, at);
