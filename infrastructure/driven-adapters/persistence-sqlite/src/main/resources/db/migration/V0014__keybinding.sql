-- What the user chose for a keyboard shortcut instead of the default (editable user data: versioned and
-- soft-deletable). A NULL shortcut means the user removed the shortcut of that action. The shortcut text is
-- the neutral form (for example ctrl+shift+KeyK), the same on every frontend.
CREATE TABLE keybinding (
    id TEXT PRIMARY KEY,
    action_id TEXT NOT NULL,
    shortcut TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    deleted_at TEXT
);

CREATE UNIQUE INDEX idx_keybinding_action ON keybinding (action_id) WHERE deleted_at IS NULL;
