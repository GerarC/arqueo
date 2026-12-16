package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.MovementClassificationRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link MovementClassificationCommandPort}. One handle per call. */
public final class MovementClassificationCommandAdapter implements MovementClassificationCommandPort {

    private final SqliteDatabase database;

    public MovementClassificationCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void applyRuleResults(List<MovementClassification> upserts, Collection<UUID> clears, Instant at) {
        database.jdbi().useHandle(handle -> {
            MovementClassificationRepository repository = new MovementClassificationRepository(handle);
            handle.inTransaction(inner -> {
                clears.forEach(movementId -> repository.clearRule(movementId, at));
                upserts.forEach(classification -> repository.upsertRule(classification, at));
                return null;
            });
        });
    }

    @Override
    public void saveManual(MovementClassification classification, Instant at) {
        database.jdbi().useHandle(handle -> new MovementClassificationRepository(handle).upsertManual(classification, at));
    }

    @Override
    public void savePlugin(MovementClassification classification, Instant at) {
        database.jdbi().useHandle(handle -> new MovementClassificationRepository(handle).upsertPlugin(classification, at));
    }

    @Override
    public void clearPlugin(UUID movementId, Instant at) {
        database.jdbi().useHandle(handle -> new MovementClassificationRepository(handle).clearPlugin(movementId, at));
    }

    @Override
    public void clearManual(UUID movementId, Instant at) {
        database.jdbi().useHandle(handle -> new MovementClassificationRepository(handle).clearManual(movementId, at));
    }
}