package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.mapper.KeybindingMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.repository.KeybindingRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link KeybindingQueryPort}. One handle per call. */
public final class KeybindingQueryAdapter implements KeybindingQueryPort {

    private final SqliteDatabase database;
    private final KeybindingMapper mapper = new KeybindingMapper();

    public KeybindingQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<KeybindingOverride> findAll() {
        return database.jdbi().withHandle(handle -> new KeybindingRepository(handle).findAll().stream().map(mapper::toOverride).toList());
    }
}
