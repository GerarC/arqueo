package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.ChangeLogRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link ChangeLogQueryPort}. One handle per call. */
public final class ChangeLogQueryAdapter implements ChangeLogQueryPort {

    private final SqliteDatabase database;

    public ChangeLogQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ChangeRecord> findByActor(String actor) {
        return database.jdbi().withHandle(handle -> new ChangeLogRepository(handle).findByActor(actor));
    }
}
