package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository.KeybindingRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.Objects;

/** SQLite implementation of {@link KeybindingCommandPort}. One handle per call. */
public final class KeybindingCommandAdapter implements KeybindingCommandPort {

    private final SqliteDatabase database;

    public KeybindingCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void save(KeybindingOverride override, Instant at) {
        database.jdbi().useHandle(handle -> new KeybindingRepository(handle).save(override, at));
    }

    @Override
    public void delete(String actionId, Instant at) {
        database.jdbi().useHandle(handle -> new KeybindingRepository(handle).delete(actionId, at));
    }

    @Override
    public void deleteAll(Instant at) {
        database.jdbi().useHandle(handle -> new KeybindingRepository(handle).deleteAll(at));
    }
}
