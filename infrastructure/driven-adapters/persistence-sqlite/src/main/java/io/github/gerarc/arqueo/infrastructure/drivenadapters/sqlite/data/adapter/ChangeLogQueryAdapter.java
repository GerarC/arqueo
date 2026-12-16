package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.ChangeLogRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link ChangeLogQueryPort}. One connection per call. */
public final class ChangeLogQueryAdapter implements ChangeLogQueryPort {

    private final SqliteDatabase database;

    public ChangeLogQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ChangeRecord> findByActor(String actor) {
        try (Connection connection = database.connect()) {
            return new ChangeLogRepository(connection).findByActor(actor);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
