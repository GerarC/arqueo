package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link ClassificationRuleCommandPort}. One handle per call. */
public final class ClassificationRuleCommandAdapter implements ClassificationRuleCommandPort {

    private final SqliteDatabase database;

    public ClassificationRuleCommandAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void insert(ClassificationRule rule, Instant at) {
        database.jdbi().useHandle(handle -> new ClassificationRuleRepository(handle).insert(rule, at));
    }

    @Override
    public void update(ClassificationRule rule, Instant at) {
        database.jdbi().useHandle(handle -> new ClassificationRuleRepository(handle).update(rule, at));
    }

    @Override
    public void delete(UUID ruleId, Instant at) {
        database.jdbi().useHandle(handle -> new ClassificationRuleRepository(handle).delete(ruleId, at));
    }

    @Override
    public void reorder(List<UUID> orderedRuleIds, Instant at) {
        database.jdbi().useHandle(handle -> {
            ClassificationRuleRepository repository = new ClassificationRuleRepository(handle);
            handle.inTransaction(inner -> {
                for (int i = 0; i < orderedRuleIds.size(); i++) {
                    repository.setPriority(orderedRuleIds.get(i), i + 1, at);
                }
                return null;
            });
        });
    }
}