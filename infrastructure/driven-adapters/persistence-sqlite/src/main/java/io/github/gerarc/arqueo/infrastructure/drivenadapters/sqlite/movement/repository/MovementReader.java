package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.repository;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.utils.constants.MovementReaderConstants.ACCOUNT_FILTER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.utils.constants.MovementReaderConstants.LINE_ORDER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.utils.constants.MovementReaderConstants.LINE_SELECT;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row.StatementLineRow;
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
