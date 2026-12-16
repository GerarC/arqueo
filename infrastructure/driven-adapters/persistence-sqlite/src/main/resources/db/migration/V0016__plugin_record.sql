-- The data plugins keep for themselves, in collections of their own. A plugin only ever sees its own rows (the plugin id
-- is part of the key). Values are text (a properties text). Never read by the application's entities.
CREATE TABLE plugin_record (
    plugin_id TEXT NOT NULL,
    collection TEXT NOT NULL,
    record_id TEXT NOT NULL,
    field_values TEXT NOT NULL,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT,
    PRIMARY KEY (plugin_id, collection, record_id)
);
