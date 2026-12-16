package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.MovementClassificationRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link MovementClassificationCommandPort}. One connection per call. */
public final class MovementClassificationCommandAdapter implements MovementClassificationCommandPort {

    private final SqliteDatabase database;

    public MovementClassificationCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void applyRuleResults(List<MovementClassification> upserts, Collection<UUID> clears, Instant at) {
        try (Connection connection = database.connect()) {
            MovementClassificationRepository repository = new MovementClassificationRepository(connection);
            Jdbc.inTransaction(connection, () -> {
                clears.forEach(movementId -> repository.clearRule(movementId, at));
                upserts.forEach(classification -> repository.upsertRule(classification, at));
                return null;
            });
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void saveManual(MovementClassification classification, Instant at) {
        try (Connection connection = database.connect()) {
            new MovementClassificationRepository(connection).upsertManual(classification, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void savePlugin(MovementClassification classification, Instant at) {
        try (Connection connection = database.connect()) {
            new MovementClassificationRepository(connection).upsertPlugin(classification, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void clearPlugin(UUID movementId, Instant at) {
        try (Connection connection = database.connect()) {
            new MovementClassificationRepository(connection).clearPlugin(movementId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void clearManual(UUID movementId, Instant at) {
        try (Connection connection = database.connect()) {
            new MovementClassificationRepository(connection).clearManual(movementId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}