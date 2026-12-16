package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.ClassificationRuleRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link ClassificationRuleQueryPort}. One handle per call. */
public final class ClassificationRuleQueryAdapter implements ClassificationRuleQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public ClassificationRuleQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ClassificationRule> findAll() {
        return database.jdbi().withHandle(handle -> new ClassificationRuleRepository(handle).findAll().stream().map(mapper::toRule).toList());
    }

    @Override
    public Optional<ClassificationRule> find(UUID ruleId) {
        return database.jdbi().withHandle(handle -> new ClassificationRuleRepository(handle).find(ruleId.toString()).stream()
                    .map(mapper::toRule).findFirst());
    }
}