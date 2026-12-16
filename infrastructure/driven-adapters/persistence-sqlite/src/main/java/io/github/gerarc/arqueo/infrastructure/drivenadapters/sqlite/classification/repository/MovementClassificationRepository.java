package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository;

import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model.CandidateRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model.RuleClassificationRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model.UnclassifiedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.EffectiveClassificationConstants;

import java.sql.Connection;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.utils.constants.MovementClassificationRepositoryConstants.LIVE_SOURCE;

/** SQL of the {@code movement_classification} table and of the movement reads the rules need. */
public final class MovementClassificationRepository {

    private final Connection connection;

    public MovementClassificationRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Writes a rule classification. A row set by hand is never overwritten; a deleted row is brought back.
     */
    public void upsertRule(MovementClassification classification, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO movement_classification (movement_id, transaction_type, category_id, origin, rule_id,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, 'RULE', ?, ?, ?, 1)"
                        + " ON CONFLICT (movement_id) DO UPDATE SET transaction_type = excluded.transaction_type,"
                        + " category_id = excluded.category_id, rule_id = excluded.rule_id, origin = 'RULE',"
                        + " updated_at = excluded.updated_at, version = movement_classification.version + 1,"
                        + " deleted_at = NULL WHERE movement_classification.origin = 'RULE'"
                        + " OR movement_classification.deleted_at IS NOT NULL",
                classification.movementId(), classification.type().orElse(null),
                classification.categoryId().orElse(null), classification.ruleId().orElse(null), now, now);
    }

    /** Soft-deletes the rule classification of the movement; a manual one is left alone. */
    public void clearRule(UUID movementId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE movement_classification SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE movement_id = ? AND origin = 'RULE' AND deleted_at IS NULL",
                now, now, movementId);
    }

    /** Writes a plugin classification over a rule one; a live manual classification is never overwritten. */
    public void upsertPlugin(MovementClassification classification, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO movement_classification (movement_id, transaction_type, category_id, origin, rule_id,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, 'PLUGIN', NULL, ?, ?, 1)"
                        + " ON CONFLICT (movement_id) DO UPDATE SET transaction_type = excluded.transaction_type,"
                        + " category_id = excluded.category_id, rule_id = NULL, origin = 'PLUGIN',"
                        + " updated_at = excluded.updated_at, version = movement_classification.version + 1,"
                        + " deleted_at = NULL WHERE movement_classification.origin <> 'MANUAL'"
                        + " OR movement_classification.deleted_at IS NOT NULL",
                classification.movementId(), classification.type().orElse(null),
                classification.categoryId().orElse(null), now, now);
    }

    /** Soft-deletes the plugin classification of the movement. */
    public void clearPlugin(UUID movementId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE movement_classification SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE movement_id = ? AND origin = 'PLUGIN' AND deleted_at IS NULL",
                now, now, movementId);
    }

    /** Writes the manual classification, replacing whatever the movement had. */
    public void upsertManual(MovementClassification classification, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO movement_classification (movement_id, transaction_type, category_id, origin, rule_id,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, 'MANUAL', NULL, ?, ?, 1)"
                        + " ON CONFLICT (movement_id) DO UPDATE SET transaction_type = excluded.transaction_type,"
                        + " category_id = excluded.category_id, rule_id = NULL, origin = 'MANUAL',"
                        + " updated_at = excluded.updated_at, version = movement_classification.version + 1,"
                        + " deleted_at = NULL",
                classification.movementId(), classification.type().orElse(null),
                classification.categoryId().orElse(null), now, now);
    }

    /** Soft-deletes the manual classification of the movement. */
    public void clearManual(UUID movementId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE movement_classification SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE movement_id = ? AND origin = 'MANUAL' AND deleted_at IS NULL",
                now, now, movementId);
    }

    /** Every live movement that has no manual classification, with the account facts the rules look at. */
    public List<CandidateRow> findRuleCandidates() {
        return Jdbc.query(connection,
                "SELECT m.id, a.kind, a.institution_code, m.amount, m.description_key, m.booking_date,"
                        + " COALESCE((SELECT MIN(s.description) FROM movement_source s WHERE s.movement_id = m.id"
                        + " AND s.deleted_at IS NULL), m.description_key) FROM movement m"
                        + " JOIN account a ON a.id = m.account_id"
                        + " LEFT JOIN movement_classification mc ON mc.movement_id = m.id AND mc.deleted_at IS NULL"
                        + " WHERE m.deleted_at IS NULL AND (mc.movement_id IS NULL OR mc.origin = 'RULE')"
                        + " ORDER BY m.id",
                rs -> new CandidateRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7)));
    }

    public List<RuleClassificationRow> findRuleClassifications() {
        return Jdbc.query(connection,
                "SELECT movement_id, transaction_type, category_id, rule_id FROM movement_classification"
                        + " WHERE origin = 'RULE' AND deleted_at IS NULL",
                rs -> new RuleClassificationRow(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4)));
    }

    /** The live manual classification of a movement, when it has one. */
    public java.util.Optional<io.github.gerarc.arqueo.domain.classification.model.MovementClassification> findManual(
            UUID movementId) {
        return Jdbc.query(connection,
                "SELECT transaction_type, category_id FROM movement_classification"
                        + " WHERE movement_id = ? AND origin = 'MANUAL' AND deleted_at IS NULL",
                rs -> new io.github.gerarc.arqueo.domain.classification.model.MovementClassification(movementId,
                        java.util.Optional.ofNullable(rs.getString(1))
                                .map(io.github.gerarc.arqueo.domain.statement.model.TransactionType::valueOf),
                        java.util.Optional.ofNullable(rs.getString(2)).map(UUID::fromString),
                        io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin.MANUAL,
                        java.util.Optional.empty()),
                movementId.toString()).stream().findFirst();
    }

    /** The live plugin classification of a movement, when it has one. */
    public java.util.Optional<io.github.gerarc.arqueo.domain.classification.model.MovementClassification> findPlugin(
            UUID movementId) {
        return Jdbc.query(connection,
                "SELECT transaction_type, category_id FROM movement_classification"
                        + " WHERE movement_id = ? AND origin = 'PLUGIN' AND deleted_at IS NULL",
                rs -> new io.github.gerarc.arqueo.domain.classification.model.MovementClassification(movementId,
                        java.util.Optional.ofNullable(rs.getString(1))
                                .map(io.github.gerarc.arqueo.domain.statement.model.TransactionType::valueOf),
                        java.util.Optional.ofNullable(rs.getString(2)).map(UUID::fromString),
                        io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin.PLUGIN,
                        java.util.Optional.empty()),
                movementId.toString()).stream().findFirst();
    }

    public boolean movementExists(UUID movementId) {
        return !Jdbc.query(connection, "SELECT 1 FROM movement WHERE id = ? AND deleted_at IS NULL",
                rs -> rs.getInt(1), movementId.toString()).isEmpty();
    }

    /** Live movements with a live source whose effective type is unclassified, in the inclusive range. */
    public List<UnclassifiedRow> findUnclassified(String from, String to) {
        return Jdbc.query(connection,
                "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency,"
                        + " (SELECT ms.description" + LIVE_SOURCE
                        + " ORDER BY s.period_from, d.sha256, ms.row_ordinal LIMIT 1)"
                        + " FROM movement m" + EffectiveClassificationConstants.JOIN
                        + " WHERE m.deleted_at IS NULL AND " + EffectiveClassificationConstants.TYPE + " = 'UNCLASSIFIED'"
                        + " AND m.booking_date >= ? AND m.booking_date <= ?"
                        + " AND EXISTS (SELECT 1" + LIVE_SOURCE + ") ORDER BY m.booking_date DESC, m.id",
                rs -> new UnclassifiedRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6)),
                from, to);
    }

    /** Live movements with a live source per effective type. */
    public Map<String, Long> countByType() {
        Map<String, Long> counts = new HashMap<>();
        Jdbc.query(connection,
                "SELECT " + EffectiveClassificationConstants.TYPE + ", COUNT(*) FROM movement m" + EffectiveClassificationConstants.JOIN
                        + " WHERE m.deleted_at IS NULL AND EXISTS (SELECT 1" + LIVE_SOURCE + ") GROUP BY 1",
                rs -> counts.put(rs.getString(1), rs.getLong(2)));
        return counts;
    }

    /** Live movements with a live source per effective category id; the key null counts the uncategorised. */
    public Map<String, Long> countByCategory() {
        Map<String, Long> counts = new HashMap<>();
        Jdbc.query(connection,
                "SELECT " + EffectiveClassificationConstants.CATEGORY + ", COUNT(*) FROM movement m"
                        + EffectiveClassificationConstants.JOIN
                        + " WHERE m.deleted_at IS NULL AND EXISTS (SELECT 1" + LIVE_SOURCE + ") GROUP BY 1",
                rs -> counts.put(rs.getString(1), rs.getLong(2)));
        return counts;
    }
}
