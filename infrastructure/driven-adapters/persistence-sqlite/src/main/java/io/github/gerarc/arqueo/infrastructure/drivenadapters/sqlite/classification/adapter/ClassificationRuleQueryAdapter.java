package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link ClassificationRuleQueryPort}. One connection per call. */
public final class ClassificationRuleQueryAdapter implements ClassificationRuleQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public ClassificationRuleQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ClassificationRule> findAll() {
        try (Connection connection = database.connect()) {
            return new ClassificationRuleRepository(connection).findAll().stream().map(mapper::toRule).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public Optional<ClassificationRule> find(UUID ruleId) {
        try (Connection connection = database.connect()) {
            return new ClassificationRuleRepository(connection).find(ruleId.toString()).stream()
                    .map(mapper::toRule).findFirst();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}