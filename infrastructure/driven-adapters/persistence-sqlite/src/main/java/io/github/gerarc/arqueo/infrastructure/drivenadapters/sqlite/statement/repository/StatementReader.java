package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TermRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.DetailRow;
import java.util.UUID;
import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.*;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.FigureNames;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementReaderConstants.HEAD_SELECT;

/** Reads live statements. A statement is live when neither it nor its document is soft-deleted. */
public final class StatementReader {

    private final Handle handle;

    public StatementReader(Handle handle) {
        this.handle = handle;
    }

    /**
     * Live statements of an account, in one currency, whose period overlaps the given inclusive range, oldest
     * first. The currency of a statement is the one of its closing balance figure.
     */
    public List<StatementHeadRow> findOverlappingHeads(String accountId, String currency, String from, String to) {
        return handle.select(HEAD_SELECT + " AND s.account_id = ? AND s.period_from <= ? AND s.period_to >= ?"
                        + " AND EXISTS (SELECT 1 FROM statement_figure f WHERE f.statement_id = s.id"
                        + " AND f.name = '" + FigureNames.CLOSING_BALANCE + "' AND f.currency = ?"
                        + " AND f.deleted_at IS NULL)"
                        + " ORDER BY s.period_from, d.sha256", accountId, to, from, currency).map((rs, ctx) -> head(rs)).list();
    }

    /** Every live statement, ordered by period start then document hash. */
    public List<StatementHeadRow> findHeads() {
        return handle.select(HEAD_SELECT + " ORDER BY s.period_from, d.sha256, s.ordinal").map((rs, ctx) -> head(rs)).list();
    }

    /** The live statements of the document with the given hash, in document order. */
    public List<StatementHeadRow> findHeadsBySha256(String sha256) {
        return handle.select(HEAD_SELECT + " AND d.sha256 = ? ORDER BY s.ordinal", sha256).map((rs, ctx) -> head(rs)).list();
    }

    /** The dates and rates of a statement. */
    public List<TermRow> findTerms(String statementId) {
        return handle.select("SELECT statement_id, kind, detail, value, page, line FROM statement_term"
                        + " WHERE statement_id = ? AND deleted_at IS NULL ORDER BY kind, detail", statementId)
                .map((rs, ctx) -> new TermRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getInt(6))).list();
    }

    public List<FigureRow> findFigures(String statementId) {
        return handle.select("SELECT id, statement_id, name, amount, currency, page, line FROM statement_figure"
                        + " WHERE statement_id = ? AND deleted_at IS NULL ORDER BY name", statementId).map((rs, ctx) -> new FigureRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getInt(6), rs.getInt(7))).list();
    }

    /** The positions of a portfolio snapshot, in document order (none for other statements). */
    public List<PositionRow> findPositions(String statementId) {
        return handle.select("SELECT id, statement_id, ordinal, kind, label, quantity, unit_price, cost_price, acquired_on,"
                        + " amount, currency, page, line FROM portfolio_position"
                        + " WHERE statement_id = ? AND deleted_at IS NULL ORDER BY ordinal", statementId).map((rs, ctx) -> new PositionRow(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
                        rs.getString(10), rs.getString(11), rs.getInt(12), rs.getInt(13))).list();
    }

    /** The movement ids of each statement of a document, by statement ordinal and in row order. */
    public List<List<UUID>> findMovementIds(String documentId) {
        List<String> statements = handle.select("SELECT id FROM statement WHERE document_id = ?"
                        + " AND deleted_at IS NULL ORDER BY ordinal", documentId)
                .map((rs, ctx) -> rs.getString(1)).list();
        return statements.stream().map(statement -> handle.select("SELECT movement_id FROM movement_source"
                        + " WHERE statement_id = ? AND deleted_at IS NULL ORDER BY row_ordinal", statement)
                .map((rs, ctx) -> UUID.fromString(rs.getString(1))).list()).toList();
    }

    /** The key columns of the movements a statement lists, in document order. */
    public List<KeyRow> findKeys(String statementId) {
        return handle.select("SELECT m.booking_date, m.amount, m.currency, m.description_key, m.occurrence"
                        + " FROM movement_source ms JOIN movement m ON m.id = ms.movement_id"
                        + " WHERE ms.statement_id = ? AND ms.deleted_at IS NULL ORDER BY ms.row_ordinal", statementId).map((rs, ctx) -> new KeyRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5))).list();
    }

    /** The lines of a statement in document order, each joined with its movement. */
    public List<TransactionRow> findTransactions(String statementId) {
        return handle.select("SELECT m.booking_date, m.amount, m.currency, m.type, ms.page, ms.line, ms.description,"
                        + " ms.balance_after, ms.balance_currency, d.movement_source_id, d.installment,"
                        + " d.installments, d.pending_amount, d.pending_currency, d.monthly_rate, d.annual_rate"
                        + " FROM movement_source ms JOIN movement m ON m.id = ms.movement_id"
                        + " LEFT JOIN movement_detail d ON d.movement_source_id = ms.id AND d.deleted_at IS NULL"
                        + " WHERE ms.statement_id = ? AND ms.deleted_at IS NULL ORDER BY ms.row_ordinal", statementId).map((rs, ctx) -> new TransactionRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getInt(6), rs.getString(7), rs.getString(8), rs.getString(9), detail(rs))).list();
    }

    private static DetailRow detail(ResultSet rs) throws SQLException {
        String sourceId = rs.getString(10);
        return sourceId == null ? null : new DetailRow(sourceId, integer(rs, 11), integer(rs, 12), rs.getString(13),
                rs.getString(14), rs.getString(15), rs.getString(16));
    }

    private static Integer integer(ResultSet rs, int column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private static StatementHeadRow head(ResultSet rs) throws SQLException {
        return new StatementHeadRow(
                rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8),
                new AccountRow(rs.getString(9), rs.getString(10), rs.getString(11), rs.getString(12),
                        rs.getString(13)),
                rs.getString(14) != null);
    }
}
