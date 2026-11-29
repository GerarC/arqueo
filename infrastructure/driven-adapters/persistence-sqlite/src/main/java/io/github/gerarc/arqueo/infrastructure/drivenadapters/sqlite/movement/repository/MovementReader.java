package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row.StatementLineRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.EffectiveClassification;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Reads the lines of live statements. A line is live when the movement, the movement source, the statement
 * and the document are all not soft-deleted and the document is imported.
 */
public final class MovementReader {

    private static final String LINE_SELECT =
            "SELECT s.id, d.id, d.sha256, s.period_from, ms.row_ordinal, m.id, m.account_id, m.booking_date,"
                    + " m.amount, m.currency, ms.description, ms.balance_after, ms.balance_currency,"
                    + " ms.page, ms.line, " + EffectiveClassification.TYPE + ","
                    + " " + EffectiveClassification.IN_TRANSFER + ", " + EffectiveClassification.CATEGORY
                    + " FROM movement_source ms"
                    + " JOIN movement m ON m.id = ms.movement_id"
                    + " JOIN statement s ON s.id = ms.statement_id"
                    + " JOIN document d ON d.id = s.document_id"
                    + EffectiveClassification.JOIN
                    + " WHERE ms.deleted_at IS NULL AND m.deleted_at IS NULL AND s.deleted_at IS NULL"
                    + " AND d.deleted_at IS NULL AND d.status = 'IMPORTED'"
                    + " AND s.period_from <= ? AND s.period_to >= ?";
    private static final String ACCOUNT_FILTER = " AND s.account_id = ?";
    private static final String LINE_ORDER = " ORDER BY s.period_from, d.sha256, s.ordinal, ms.row_ordinal";

    private final Connection connection;

    public MovementReader(Connection connection) {
        this.connection = connection;
    }

    /** Lines of the live statements overlapping the inclusive range (ISO dates), for all accounts. */
    public List<StatementLineRow> findLines(String from, String to) {
        return Jdbc.query(connection, LINE_SELECT + LINE_ORDER, MovementReader::line, to, from);
    }

    /** Lines of the live statements of one account overlapping the inclusive range (ISO dates). */
    public List<StatementLineRow> findLines(String accountId, String from, String to) {
        return Jdbc.query(connection, LINE_SELECT + ACCOUNT_FILTER + LINE_ORDER, MovementReader::line,
                to, from, accountId);
    }

    private static StatementLineRow line(ResultSet rs) throws SQLException {
        return new StatementLineRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getInt(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
                rs.getString(10), rs.getString(11), rs.getString(12), rs.getString(13), rs.getInt(14),
                rs.getInt(15), rs.getString(16), rs.getInt(17) != 0, rs.getString(18));
    }
}
