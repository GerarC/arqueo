package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link ClassificationRuleCommandPort}. One connection per call. */
public final class ClassificationRuleCommandAdapter implements ClassificationRuleCommandPort {

    private final SqliteDatabase database;

    public ClassificationRuleCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void insert(ClassificationRule rule, Instant at) {
        try (Connection connection = database.connect()) {
            new ClassificationRuleRepository(connection).insert(rule, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void update(ClassificationRule rule, Instant at) {
        try (Connection connection = database.connect()) {
            new ClassificationRuleRepository(connection).update(rule, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void delete(UUID ruleId, Instant at) {
        try (Connection connection = database.connect()) {
            new ClassificationRuleRepository(connection).delete(ruleId, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void reorder(List<UUID> orderedRuleIds, Instant at) {
        try (Connection connection = database.connect()) {
            ClassificationRuleRepository repository = new ClassificationRuleRepository(connection);
            Jdbc.inTransaction(connection, () -> {
                for (int i = 0; i < orderedRuleIds.size(); i++) {
                    repository.setPriority(orderedRuleIds.get(i), i + 1, at);
                }
                return null;
            });
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}