package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.mapper.KeybindingMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository.KeybindingRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link KeybindingQueryPort}. One connection per call. */
public final class KeybindingQueryAdapter implements KeybindingQueryPort {

    private final SqliteDatabase database;
    private final KeybindingMapper mapper = new KeybindingMapper();

    public KeybindingQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<KeybindingOverride> findAll() {
        try (Connection connection = database.connect()) {
            return new KeybindingRepository(connection).findAll().stream().map(mapper::toOverride).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
