package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository;

import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.ActiveMatchRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.MovementSourceLineRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.TransferCandidateRow;
import java.sql.Connection;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** SQL of the {@code transfer_match} table and of the movement reads it needs. */
public final class TransferMatchRepository {

    private static final String LIVE_SOURCE_SELECT =
            "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, ms.description, ms.balance_after,"
                    + " ms.balance_currency, d.sha256, ms.page, ms.line"
                    + " FROM movement_source ms"
                    + " JOIN movement m ON m.id = ms.movement_id"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.deleted_at IS NULL AND m.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED' AND m.id = ?"
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal";

    private final Connection connection;

    public TransferMatchRepository(Connection connection) {
        this.connection = connection;
    }

    /** Inserts a new match (version 1). */
    public void insert(TransferMatch match, Instant at) {
        String now = at.toString();
        Jdbc.execute(connection,
                "INSERT INTO transfer_match (id, outflow_movement_id, inflow_movement_id, rule_code, status,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, 1)",
                match.id(), match.outflowMovementId(), match.inflowMovementId(), match.ruleCode(), match.status(),
                now, now);
    }

    /** Marks the active match as removed, version + 1. */
    public void markRemoved(UUID matchId, Instant at) {
        Jdbc.execute(connection,
                "UPDATE transfer_match SET status = 'REMOVED', updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND status = 'ACTIVE' AND deleted_at IS NULL",
                at.toString(), matchId.toString());
    }

    public boolean activeExists(UUID matchId) {
        return !Jdbc.query(connection,
                "SELECT 1 FROM transfer_match WHERE id = ? AND status = 'ACTIVE' AND deleted_at IS NULL",
                rs -> rs.getInt(1), matchId.toString()).isEmpty();
    }

    /** Every non-deleted movement that is not in an active match. */
    public List<TransferCandidateRow> findUnmatchedCandidates() {
        return Jdbc.query(connection,
                "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, m.description_key"
                        + " FROM movement m WHERE m.deleted_at IS NULL"
                        + " AND m.id NOT IN (SELECT outflow_movement_id FROM transfer_match WHERE status = 'ACTIVE')"
                        + " AND m.id NOT IN (SELECT inflow_movement_id FROM transfer_match WHERE status = 'ACTIVE')",
                rs -> new TransferCandidateRow(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6)));
    }

    /** Outflow and inflow ids of every stored match, whatever its status. */
    public List<String[]> findAllPairs() {
        return Jdbc.query(connection,
                "SELECT outflow_movement_id, inflow_movement_id FROM transfer_match",
                rs -> new String[] {rs.getString(1), rs.getString(2)});
    }

    /**
     * Active matches whose pair is booked in the range (ISO dates, inclusive bounds), or all when a bound is
     * null.
     */
    public List<ActiveMatchRow> findActive(String from, String to) {
        String select = "SELECT t.id, t.outflow_movement_id, t.inflow_movement_id FROM transfer_match t"
                + " JOIN movement o ON o.id = t.outflow_movement_id"
                + " WHERE t.status = 'ACTIVE' AND t.deleted_at IS NULL";
        String order = " ORDER BY o.booking_date, t.id";
        Jdbc.RowMapper<ActiveMatchRow> mapper =
                rs -> new ActiveMatchRow(rs.getString(1), rs.getString(2), rs.getString(3));
        if (from == null || to == null) {
            return Jdbc.query(connection, select + order, mapper);
        }
        return Jdbc.query(connection, select + " AND o.booking_date >= ? AND o.booking_date <= ?" + order,
                mapper, from, to);
    }

    /** The live sources of the movement, primary source first (ADR 0018). */
    public List<MovementSourceLineRow> findLiveSources(String movementId) {
        return Jdbc.query(connection, LIVE_SOURCE_SELECT,
                rs -> new MovementSourceLineRow(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                        rs.getString(9), rs.getInt(10), rs.getInt(11)),
                movementId);
    }
}
