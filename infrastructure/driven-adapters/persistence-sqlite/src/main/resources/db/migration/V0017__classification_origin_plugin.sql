-- A classification can also come from a plugin (origin PLUGIN): it wins over the rules and loses to the user's own.
-- SQLite cannot change a CHECK, so the table is rebuilt. Change log operations grow too (DELETE, BATCH).
CREATE TABLE movement_classification_new (
    movement_id TEXT PRIMARY KEY REFERENCES movement (id),
    transaction_type TEXT,
    category_id TEXT REFERENCES category (id),
    origin TEXT NOT NULL CHECK (origin IN ('RULE', 'MANUAL', 'PLUGIN')),
    rule_id TEXT REFERENCES classification_rule (id),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    CHECK (transaction_type IS NOT NULL OR category_id IS NOT NULL)
);

INSERT INTO movement_classification_new (movement_id, transaction_type, category_id, origin, rule_id, created_at,
    updated_at, version, deleted_at)
SELECT movement_id, transaction_type, category_id, origin, rule_id, created_at, updated_at, version, deleted_at
FROM movement_classification;

DROP TABLE movement_classification;
ALTER TABLE movement_classification_new RENAME TO movement_classification;

CREATE TABLE change_log_new (
    id TEXT PRIMARY KEY,
    at TEXT NOT NULL,
    actor TEXT NOT NULL,
    entity TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('CREATE', 'UPDATE', 'DELETE', 'BATCH')),
    before_values TEXT NOT NULL,
    after_values TEXT NOT NULL,
    undone_at TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

INSERT INTO change_log_new SELECT id, at, actor, entity, entity_id, operation, before_values, after_values, undone_at,
    created_at, updated_at, version, deleted_at FROM change_log;

DROP TABLE change_log;
ALTER TABLE change_log_new RENAME TO change_log;
CREATE INDEX idx_change_log_actor ON change_log (actor, at);
