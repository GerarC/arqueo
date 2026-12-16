package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository.MovementClassificationRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/** SQLite implementation of {@link MovementClassificationQueryPort}. One connection per call. */
public final class MovementClassificationQueryAdapter implements MovementClassificationQueryPort {

    private final SqliteDatabase database;
    private final ClassificationMapper mapper = new ClassificationMapper();

    public MovementClassificationQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<ClassificationCandidate> findRuleCandidates() {
        try (Connection connection = database.connect()) {
            return new MovementClassificationRepository(connection).findRuleCandidates().stream()
                    .map(mapper::toCandidate).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public Map<UUID, MovementClassification> findRuleClassifications() {
        try (Connection connection = database.connect()) {
            Map<UUID, MovementClassification> result = new HashMap<>();
            new MovementClassificationRepository(connection).findRuleClassifications().stream()
                    .map(mapper::toRuleClassification)
                    .forEach(classification -> result.put(classification.movementId(), classification));
            return result;
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public java.util.Optional<MovementClassification> findManual(UUID movementId) {
        try (Connection connection = database.connect()) {
            return new MovementClassificationRepository(connection).findManual(movementId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public java.util.Optional<MovementClassification> findPlugin(UUID movementId) {
        try (Connection connection = database.connect()) {
            return new MovementClassificationRepository(connection).findPlugin(movementId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean movementExists(UUID movementId) {
        try (Connection connection = database.connect()) {
            return new MovementClassificationRepository(connection).movementExists(movementId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<UnclassifiedMovement> findUnclassified(DateRange range) {
        try (Connection connection = database.connect()) {
            return new MovementClassificationRepository(connection)
                    .findUnclassified(range.from().toString(), range.to().toString()).stream()
                    .map(mapper::toUnclassified).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public ClassificationSummary summarise() {
        try (Connection connection = database.connect()) {
            MovementClassificationRepository repository = new MovementClassificationRepository(connection);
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
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}