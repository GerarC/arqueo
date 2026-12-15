package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository.KeybindingRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;

/** SQLite implementation of {@link KeybindingCommandPort}. One connection per call. */
public final class KeybindingCommandAdapter implements KeybindingCommandPort {

    private final SqliteDatabase database;

    public KeybindingCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void save(KeybindingOverride override, Instant at) {
        try (Connection connection = database.connect()) {
            new KeybindingRepository(connection).save(override, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void delete(String actionId, Instant at) {
        try (Connection connection = database.connect()) {
            new KeybindingRepository(connection).delete(actionId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void deleteAll(Instant at) {
        try (Connection connection = database.connect()) {
            new KeybindingRepository(connection).deleteAll(at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
