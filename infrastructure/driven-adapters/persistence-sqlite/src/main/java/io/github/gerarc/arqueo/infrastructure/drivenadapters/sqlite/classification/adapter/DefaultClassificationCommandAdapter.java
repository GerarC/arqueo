package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.CategoryRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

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
        database.jdbi().useHandle(handle -> {
            CategoryRepository categoryRepository = new CategoryRepository(handle);
            ClassificationRuleRepository ruleRepository = new ClassificationRuleRepository(handle);
            handle.inTransaction(inner -> {
                categories.forEach(category -> categoryRepository.insert(category, at));
                rules.forEach(rule -> ruleRepository.insert(rule, at));
                return null;
            });
        });
    }
}