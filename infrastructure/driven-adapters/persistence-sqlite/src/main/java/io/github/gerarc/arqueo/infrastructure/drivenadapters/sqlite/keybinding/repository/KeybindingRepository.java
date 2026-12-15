package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.model.KeybindingRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** SQL of the {@code keybinding} table. */
public final class KeybindingRepository {

    private final Connection connection;

    public KeybindingRepository(Connection connection) {
        this.connection = connection;
    }

    public List<KeybindingRow> findAll() {
        return Jdbc.query(connection,
                "SELECT action_id, shortcut FROM keybinding WHERE deleted_at IS NULL ORDER BY action_id",
                rs -> new KeybindingRow(rs.getString(1), rs.getString(2)));
    }

    /** Replaces the choice for the action: the live row is changed, or a new one is inserted. */
    public void save(KeybindingOverride override, Instant at) {
        String now = at.toString();
        String shortcut = override.shortcut().map(Shortcut::value).orElse(null);
        int changed = Jdbc.update(connection,
                "UPDATE keybinding SET shortcut = ?, updated_at = ?, version = version + 1"
                        + " WHERE action_id = ? AND deleted_at IS NULL",
                shortcut, now, override.actionId());
        if (changed == 0) {
            Jdbc.execute(connection,
                    "INSERT INTO keybinding (id, action_id, shortcut, created_at, updated_at, version)"
                            + " VALUES (?, ?, ?, ?, ?, 1)",
                    UUID.randomUUID(), override.actionId(), shortcut, now, now);
        }
    }

    public void delete(String actionId, Instant at) {
        String now = at.toString();
        Jdbc.update(connection,
                "UPDATE keybinding SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE action_id = ? AND deleted_at IS NULL",
                now, now, actionId);
    }

    public void deleteAll(Instant at) {
        String now = at.toString();
        Jdbc.update(connection,
                "UPDATE keybinding SET deleted_at = ?, updated_at = ?, version = version + 1 WHERE deleted_at IS NULL",
                now, now);
    }
}
