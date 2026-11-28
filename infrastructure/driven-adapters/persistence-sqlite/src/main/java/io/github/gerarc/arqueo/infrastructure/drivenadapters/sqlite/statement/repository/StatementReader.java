package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.FigureRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.KeyRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementHeadRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TransactionRow;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Reads live statements. A statement is live when neither it nor its document is soft-deleted. */
public final class StatementReader {

    private static final String HEAD_SELECT =
            "SELECT s.id, s.document_id, d.sha256, s.parser_id, s.kind, s.period_from, s.period_to,"
                    + " s.reconciliation, a.id, a.institution_code, a.kind, a.last4, a.number_hash"
                    + " FROM statement s"
                    + " JOIN document d ON d.id = s.document_id"
                    + " JOIN account a ON a.id = s.account_id"
                    + " WHERE s.deleted_at IS NULL AND d.deleted_at IS NULL AND d.status = 'IMPORTED'";

    private final Connection connection;

    public StatementReader(Connection connection) {
        this.connection = connection;
    }

    /** Live statements of an account whose period overlaps the given inclusive range, oldest first. */
    public List<StatementHeadRow> findOverlappingHeads(String accountId, String from, String to) {
        return Jdbc.query(connection,
                HEAD_SELECT + " AND s.account_id = ? AND s.period_from <= ? AND s.period_to >= ?"
                        + " ORDER BY s.period_from, d.sha256",
                StatementReader::head, accountId, to, from);
    }

    /** Every live statement, ordered by period start then document hash. */
    public List<StatementHeadRow> findHeads() {
        return Jdbc.query(connection,
                HEAD_SELECT + " ORDER BY s.period_from, d.sha256, s.ordinal", StatementReader::head);
    }

    /** The first live statement of the document with the given hash. */
    public Optional<StatementHeadRow> findHeadBySha256(String sha256) {
        return Jdbc.query(connection,
                        HEAD_SELECT + " AND d.sha256 = ? ORDER BY s.ordinal LIMIT 1", StatementReader::head, sha256)
                .stream()
                .findFirst();
    }

    public List<FigureRow> findFigures(String statementId) {
        return Jdbc.query(connection,
                "SELECT id, statement_id, name, amount, currency, page, line FROM statement_figure"
                        + " WHERE statement_id = ? AND deleted_at IS NULL ORDER BY name",
                rs -> new FigureRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getInt(6), rs.getInt(7)),
                statementId);
    }

    /** The key columns of the movements a statement lists, in document order. */
    public List<KeyRow> findKeys(String statementId) {
        return Jdbc.query(connection,
                "SELECT m.booking_date, m.amount, m.currency, m.description_key, m.occurrence"
                        + " FROM movement_source ms JOIN movement m ON m.id = ms.movement_id"
                        + " WHERE ms.statement_id = ? AND ms.deleted_at IS NULL ORDER BY ms.row_ordinal",
                rs -> new KeyRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)),
                statementId);
    }

    /** The lines of a statement in document order, each joined with its movement. */
    public List<TransactionRow> findTransactions(String statementId) {
        return Jdbc.query(connection,
                "SELECT m.booking_date, m.amount, m.currency, m.type, ms.page, ms.line, ms.description,"
                        + " ms.balance_after, ms.balance_currency"
                        + " FROM movement_source ms JOIN movement m ON m.id = ms.movement_id"
                        + " WHERE ms.statement_id = ? AND ms.deleted_at IS NULL ORDER BY ms.row_ordinal",
                rs -> new TransactionRow(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getInt(6), rs.getString(7), rs.getString(8), rs.getString(9)),
                statementId);
    }

    private static StatementHeadRow head(ResultSet rs) throws SQLException {
        return new StatementHeadRow(
                rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getString(6), rs.getString(7), rs.getString(8),
                new AccountRow(rs.getString(9), rs.getString(10), rs.getString(11), rs.getString(12),
                        rs.getString(13)));
    }
}
