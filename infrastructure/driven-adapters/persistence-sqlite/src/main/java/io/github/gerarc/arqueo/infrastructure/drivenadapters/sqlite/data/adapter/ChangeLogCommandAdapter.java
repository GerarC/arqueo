package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.ChangeLogRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link ChangeLogCommandPort}. One handle per call. */
public final class ChangeLogCommandAdapter implements ChangeLogCommandPort {

    private final SqliteDatabase database;

    public ChangeLogCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void record(ChangeRecord change) {
        database.jdbi().useHandle(handle -> new ChangeLogRepository(handle).insert(change));
    }

    @Override
    public void markUndone(UUID changeId, Instant at) {
        database.jdbi().useHandle(handle -> new ChangeLogRepository(handle).markUndone(changeId, at));
    }
}
