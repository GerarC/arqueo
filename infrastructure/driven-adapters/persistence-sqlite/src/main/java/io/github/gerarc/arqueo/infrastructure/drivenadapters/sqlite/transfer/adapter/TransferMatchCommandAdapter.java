package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter;

import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository.TransferMatchRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link TransferMatchCommandPort}. One connection per call. */
public final class TransferMatchCommandAdapter implements TransferMatchCommandPort {

    private final SqliteDatabase database;

    public TransferMatchCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void saveNew(List<TransferMatch> matches, Instant at) {
        try (Connection connection = database.connect()) {
            TransferMatchRepository repository = new TransferMatchRepository(connection);
            Jdbc.inTransaction(connection, () -> {
                matches.forEach(match -> repository.insert(match, at));
                return null;
            });
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void markRemoved(UUID matchId, Instant at) {
        try (Connection connection = database.connect()) {
            new TransferMatchRepository(connection).markRemoved(matchId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
