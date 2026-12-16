package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.MovementClassificationRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.*;

/** SQLite implementation of {@link MovementClassificationQueryPort}. One handle per call. */
public final class MovementClassificationQueryAdapter implements MovementClassificationQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public MovementClassificationQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ClassificationCandidate> findRuleCandidates() {
        return database.jdbi().withHandle(handle -> new MovementClassificationRepository(handle).findRuleCandidates().stream()
                    .map(mapper::toCandidate).toList());
    }

    @Override
    public Map<UUID, MovementClassification> findRuleClassifications() {
        return database.jdbi().withHandle(handle -> {
            Map<UUID, MovementClassification> result = new HashMap<>();
            new MovementClassificationRepository(handle).findRuleClassifications().stream()
                    .map(mapper::toRuleClassification)
                    .forEach(classification -> result.put(classification.movementId(), classification));
            return result;
        });
    }

    @Override
    public java.util.Optional<MovementClassification> findManual(UUID movementId) {
        return database.jdbi().withHandle(handle -> new MovementClassificationRepository(handle).findManual(movementId));
    }

    @Override
    public java.util.Optional<MovementClassification> findPlugin(UUID movementId) {
        return database.jdbi().withHandle(handle -> new MovementClassificationRepository(handle).findPlugin(movementId));
    }

    @Override
    public boolean movementExists(UUID movementId) {
        return database.jdbi().withHandle(handle -> new MovementClassificationRepository(handle).movementExists(movementId));
    }

    @Override
    public List<UnclassifiedMovement> findUnclassified(DateRange range) {
        return database.jdbi().withHandle(handle -> new MovementClassificationRepository(handle)
                    .findUnclassified(range.from().toString(), range.to().toString()).stream()
                    .map(mapper::toUnclassified).toList());
    }

    @Override
    public ClassificationSummary summarise() {
        return database.jdbi().withHandle(handle -> {
            MovementClassificationRepository repository = new MovementClassificationRepository(handle);
            Map<TransactionType, Long> byType = new HashMap<>();
            repository.countByType().forEach((type, count) -> byType.put(TransactionType.valueOf(type), count));
            Map<UUID, Long> byCategory = new HashMap<>();
            long uncategorised = 0;
            for (Map.Entry<String, Long> entry : repository.countByCategory().entrySet()) {
                if (entry.getKey() == null) {
                    uncategorised = entry.getValue();
                } else {
                    byCategory.put(UUID.fromString(entry.getKey()), entry.getValue());
                }
            }
            return new ClassificationSummary(byType, byCategory, uncategorised);
        });
    }
}