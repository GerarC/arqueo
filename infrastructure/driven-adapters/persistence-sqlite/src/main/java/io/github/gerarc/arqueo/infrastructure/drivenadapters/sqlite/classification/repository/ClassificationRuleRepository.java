package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.repository;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model.RuleRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.utils.constants.ClassificationRuleRepositoryConstants.COLUMNS;

/** SQL of the {@code classification_rule} table. */
public final class ClassificationRuleRepository {

    private final Connection connection;

    public ClassificationRuleRepository(Connection connection) {
        this.connection = connection;
    }

    /** Inserts a rule (version 1) with its priority. */
    public void insert(ClassificationRule rule, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO classification_rule (id, priority, enabled, builtin, match_mode, pattern, account_kind,"
                        + " institution, sign, transaction_type, category_id, min_amount, max_amount, day_of_month,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)",
                rule.id(), rule.priority(), rule.enabled() ? 1 : 0, rule.builtin() ? 1 : 0, rule.matchMode(),
                rule.pattern(), rule.accountKind().orElse(null), rule.institution().orElse(null), rule.sign(),
                rule.type().orElse(null), rule.categoryId().orElse(null), rule.minAmount().orElse(null),
                rule.maxAmount().orElse(null), rule.dayOfMonth().orElse(null), now, now);
    }

    /** Replaces the editable fields, version + 1. */
    public void update(ClassificationRule rule, Instant at) {
        Jdbc.execute(connection,
                "UPDATE classification_rule SET enabled = ?, match_mode = ?, pattern = ?, account_kind = ?,"
                        + " institution = ?, sign = ?, transaction_type = ?, category_id = ?, min_amount = ?, max_amount = ?,"
                        + " day_of_month = ?, updated_at = ?, version = version + 1 WHERE id = ? AND deleted_at IS NULL",
                rule.enabled() ? 1 : 0, rule.matchMode(), rule.pattern(), rule.accountKind().orElse(null),
                rule.institution().orElse(null), rule.sign(), rule.type().orElse(null),
                rule.categoryId().orElse(null), rule.minAmount().orElse(null), rule.maxAmount().orElse(null),
                rule.dayOfMonth().orElse(null), at.toString(), rule.id());
    }

    /** Soft-deletes the rule, version + 1. */
    public void delete(UUID ruleId, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "UPDATE classification_rule SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND deleted_at IS NULL",
                now, now, ruleId);
    }

    public void setPriority(UUID ruleId, int priority, Instant at) {
        Jdbc.execute(connection,
                "UPDATE classification_rule SET priority = ?, updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND deleted_at IS NULL AND priority <> ?",
                priority, at.toString(), ruleId, priority);
    }

    /**
     * The live rules in the order they are tried: the rules the user wrote first, then the predefined ones; inside
     * each group the lowest priority number first (ties by creation order). A rule the user writes therefore always
     * wins over a predefined one that matches the same movement.
     */
    public List<RuleRow> findAll() {
        return Jdbc.query(connection, COLUMNS + " ORDER BY builtin, priority, created_at, id", ClassificationRuleRepository::row);
    }

    public List<RuleRow> find(String id) {
        return Jdbc.query(connection, COLUMNS + " AND id = ?", ClassificationRuleRepository::row, id);
    }

    private static RuleRow row(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new RuleRow(rs.getString(1), rs.getInt(2), rs.getInt(3) != 0, rs.getInt(4) != 0, rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getString(10),
                rs.getString(11), rs.getString(12), rs.getString(13), (Integer) rs.getObject(14));
    }
}
