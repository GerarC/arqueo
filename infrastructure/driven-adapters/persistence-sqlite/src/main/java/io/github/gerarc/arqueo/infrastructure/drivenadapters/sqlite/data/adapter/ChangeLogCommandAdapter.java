package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.ChangeLogRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link ChangeLogCommandPort}. One connection per call. */
public final class ChangeLogCommandAdapter implements ChangeLogCommandPort {

    private final SqliteDatabase database;

    public ChangeLogCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void record(ChangeRecord change) {
        try (Connection connection = database.connect()) {
            new ChangeLogRepository(connection).insert(change);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void markUndone(UUID changeId, Instant at) {
        try (Connection connection = database.connect()) {
            new ChangeLogRepository(connection).markUndone(changeId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
