package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row.StatementLineRow;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.utils.constants.MovementReaderConstants.*;

/**
 * Reads the lines of live statements. A line is live when the movement, the movement source, the statement
 * and the document are all not soft-deleted and the document is imported.
 */
public final class MovementReader {

    private final Handle handle;

    public MovementReader(Handle handle) {
        this.handle = handle;
    }

    /** Lines of the live statements overlapping the inclusive range (ISO dates), for all accounts. */
    public List<StatementLineRow> findLines(String from, String to) {
        return handle.select(LINE_SELECT + LINE_ORDER, to, from).map((rs, ctx) -> line(rs)).list();
    }

    /** Lines of the live statements of one account overlapping the inclusive range (ISO dates). */
    public List<StatementLineRow> findLines(String accountId, String from, String to) {
        return handle.select(LINE_SELECT + ACCOUNT_FILTER + LINE_ORDER, to, from, accountId).map((rs, ctx) -> line(rs)).list();
    }

    private static StatementLineRow line(ResultSet rs) throws SQLException {
        return new StatementLineRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getInt(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
                rs.getString(10), rs.getString(11), rs.getString(12), rs.getString(13), rs.getInt(14),
                rs.getInt(15), rs.getString(16), rs.getInt(17) != 0, rs.getString(18));
    }
}
