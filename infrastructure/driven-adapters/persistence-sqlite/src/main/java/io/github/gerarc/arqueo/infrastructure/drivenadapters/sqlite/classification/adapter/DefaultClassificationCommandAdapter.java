package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.CategoryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of {@link DefaultClassificationCommandPort}: categories and rules in one transaction. */
public final class DefaultClassificationCommandAdapter implements DefaultClassificationCommandPort {

    private final SqliteDatabase database;

    public DefaultClassificationCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void saveDefaults(List<Category> categories, List<ClassificationRule> rules, Instant at) {
        try (Connection connection = database.connect()) {
            CategoryRepository categoryRepository = new CategoryRepository(connection);
            ClassificationRuleRepository ruleRepository = new ClassificationRuleRepository(connection);
            Jdbc.inTransaction(connection, () -> {
                categories.forEach(category -> categoryRepository.insert(category, at));
                rules.forEach(rule -> ruleRepository.insert(rule, at));
                return null;
            });
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}