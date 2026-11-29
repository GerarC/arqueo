package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.row.FlowRowRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.EffectiveClassification;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Reads the live movements for the analytics. A movement is live when it is not soft-deleted and has a
 * live source (same filters as the movement list); its description is the one of the primary source, chosen
 * in the order of ADR 0018 (earliest statement period start, file hash, row).
 */
public final class AnalyticsReader {

    private static final String LIVE_SOURCE =
            " FROM movement_source ms"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + " WHERE ms.movement_id = m.id AND ms.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";
    private static final String SELECT =
            "SELECT m.id, m.account_id, m.booking_date, m.amount, m.currency, " + EffectiveClassification.TYPE + ","
                    + " " + EffectiveClassification.IN_TRANSFER + ","
                    + " (SELECT ms.description" + LIVE_SOURCE
                    + " ORDER BY s.period_from, d.sha256, ms.row_ordinal LIMIT 1),"
                    + " " + EffectiveClassification.CATEGORY
                    + " FROM movement m" + EffectiveClassification.JOIN
                    + " WHERE m.deleted_at IS NULL AND m.currency = ? AND m.booking_date >= ? AND m.booking_date <= ?"
                    + " AND EXISTS (SELECT 1" + LIVE_SOURCE + ")"
                    + " ORDER BY m.booking_date, m.id";

    private final Connection connection;

    public AnalyticsReader(Connection connection) {
        this.connection = connection;
    }

    /** Live movements of the currency booked inside the inclusive range (ISO dates). */
    public List<FlowRowRecord> findFlowRows(String currency, String from, String to) {
        return Jdbc.query(connection, SELECT, AnalyticsReader::row, currency, from, to);
    }

    private static FlowRowRecord row(ResultSet rs) throws SQLException {
        String description = rs.getString(8);
        return new FlowRowRecord(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getString(6), rs.getInt(7) != 0, description == null ? "" : description, rs.getString(9));
    }
}
