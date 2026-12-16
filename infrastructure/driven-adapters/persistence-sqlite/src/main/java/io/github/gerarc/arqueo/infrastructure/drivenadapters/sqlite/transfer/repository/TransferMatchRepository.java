package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.ActiveMatchRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.MovementSourceLineRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.TransferCandidateRow;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.utils.constants.TransferMatchRepositoryConstants.LIVE_SOURCE_SELECT;

/** SQL of the {@code transfer_match} table and of the movement reads it needs. */
public final class TransferMatchRepository {

    private final Handle handle;

    public TransferMatchRepository(Handle handle) {
        this.handle = handle;
    }

    /** Inserts a new match (version 1). */
    public void insert(TransferMatch match, Instant at) {
        String now = at.toString();
        handle.execute("INSERT INTO transfer_match (id, outflow_movement_id, inflow_movement_id, rule_code, status,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, 1)", match.id(), match.outflowMovementId(), match.inflowMovementId(), match.ruleCode(), match.status(), now, now);
    }

    /** Marks the active match as removed, version + 1. */
    public void markRemoved(UUID matchId, Instant at) {
        handle.execute("UPDATE transfer_match SET status = 'REMOVED', updated_at = ?, version = version + 1"
                        + " WHERE id = ? AND status = 'ACTIVE' AND deleted_at IS NULL", at.toString(), matchId.toString());
    }

    public boolean activeExists(UUID matchId) {
        return !handle.select("SELECT 1 FROM transfer_match WHERE id = ? AND status = 'ACTIVE' AND deleted_at IS NULL", matchId.toString()).map((rs, ctx) -> rs.getInt(1)).list().isEmpty();
    }

    /** Every non-deleted movement that is not in an active match. */
    public List<TransferCandidateRow> findUnmatchedCandidates() {
        return handle.select("SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, m.description_key"
                        + " FROM movement m WHERE m.deleted_at IS NULL"
                        + " AND m.id NOT IN (SELECT outflow_movement_id FROM transfer_match WHERE status = 'ACTIVE')"
                        + " AND m.id NOT IN (SELECT inflow_movement_id FROM transfer_match WHERE status = 'ACTIVE')").map((rs, ctx) -> new TransferCandidateRow(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6))).list();
    }

    /** Outflow and inflow ids of every stored match, whatever its status. */
    public List<String[]> findAllPairs() {
        return handle.select("SELECT outflow_movement_id, inflow_movement_id FROM transfer_match").map((rs, ctx) -> new String[] {rs.getString(1), rs.getString(2)}).list();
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
        org.jdbi.v3.core.mapper.RowMapper<ActiveMatchRow> mapper =
                (rs, ctx) -> new ActiveMatchRow(rs.getString(1), rs.getString(2), rs.getString(3));
        if (from == null || to == null) {
            return handle.select(select + order).map(mapper).list();
        }
        return handle.select(select + " AND o.booking_date >= ? AND o.booking_date <= ?" + order, from, to).map(mapper).list();
    }

    /** The live sources of the movement, primary source first. */
    public List<MovementSourceLineRow> findLiveSources(String movementId) {
        return handle.select(LIVE_SOURCE_SELECT, movementId).map((rs, ctx) -> new MovementSourceLineRow(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                        rs.getString(9), rs.getInt(10), rs.getInt(11))).list();
    }
}
