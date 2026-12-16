package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.model.KeybindingRow;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** SQL of the {@code keybinding} table. */
public final class KeybindingRepository {

    private final Handle handle;

    public KeybindingRepository(Handle handle) {
        this.handle = handle;
    }

    public List<KeybindingRow> findAll() {
        return handle.select("SELECT action_id, shortcut FROM keybinding WHERE deleted_at IS NULL ORDER BY action_id").map((rs, ctx) -> new KeybindingRow(rs.getString(1), rs.getString(2))).list();
    }

    /** Replaces the choice for the action: the live row is changed, or a new one is inserted. */
    public void save(KeybindingOverride override, Instant at) {
        String now = at.toString();
        String shortcut = override.shortcut().map(Shortcut::value).orElse(null);
        int changed = handle.execute("UPDATE keybinding SET shortcut = ?, updated_at = ?, version = version + 1"
                        + " WHERE action_id = ? AND deleted_at IS NULL", shortcut, now, override.actionId());
        if (changed == 0) {
            handle.execute("INSERT INTO keybinding (id, action_id, shortcut, created_at, updated_at, version)"
                            + " VALUES (?, ?, ?, ?, ?, 1)", UUID.randomUUID(), override.actionId(), shortcut, now, now);
        }
    }

    public void delete(String actionId, Instant at) {
        String now = at.toString();
        handle.execute("UPDATE keybinding SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE action_id = ? AND deleted_at IS NULL", now, now, actionId);
    }

    public void deleteAll(Instant at) {
        String now = at.toString();
        handle.execute("UPDATE keybinding SET deleted_at = ?, updated_at = ?, version = version + 1 WHERE deleted_at IS NULL", now, now);
    }
}
