package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter;

import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository.TransferMatchRepository;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link TransferMatchCommandPort}. One handle per call. */
public final class TransferMatchCommandAdapter implements TransferMatchCommandPort {

    private final SqliteDatabase database;

    public TransferMatchCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void saveNew(List<TransferMatch> matches, Instant at) {
        database.jdbi().useHandle(handle -> {
            TransferMatchRepository repository = new TransferMatchRepository(handle);
            handle.inTransaction(inner -> {
                matches.forEach(match -> repository.insert(match, at));
                return null;
            });
        });
    }

    @Override
    public void markRemoved(UUID matchId, Instant at) {
        database.jdbi().useHandle(handle -> new TransferMatchRepository(handle).markRemoved(matchId, at));
    }
}
