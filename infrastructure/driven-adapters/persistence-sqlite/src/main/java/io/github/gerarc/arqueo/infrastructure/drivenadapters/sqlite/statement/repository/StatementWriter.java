package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository;

import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.FigureRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementSourceRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.PositionRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRows;
import java.sql.Connection;
import java.time.Instant;

/**
 * Writes the extracted facts of one statement. Facts are insert-only: re-writing the same statement adds no row.
 * The caller owns the transaction.
 */
public final class StatementWriter {

    private final Connection connection;

    public StatementWriter(Connection connection) {
        this.connection = connection;
    }

    /** Writes account, statement, figures, movements and one source per line; counts new and matched movements. */
    public ImportCounts write(StatementRows rows, Instant at) {
        String now = at.toString();
        insertAccount(rows.account(), now);
        insertStatement(rows.statement(), now);
        for (FigureRow figure : rows.figures()) {
            insertFigure(figure, now);
        }
        int created = 0;
        int matched = 0;
        for (MovementRow movement : rows.movements()) {
            if (insertMovement(movement, now) == 1) {
                created++;
            } else {
                matched++;
            }
        }
        for (MovementSourceRow source : rows.sources()) {
            insertSource(source, now);
        }
        for (PositionRow position : rows.positions()) {
            insertPosition(position, now);
        }
        return new ImportCounts(created, matched);
    }

    private void insertAccount(AccountRow row, String now) {
        Jdbc.execute(connection,
                "INSERT INTO account (id, institution_code, kind, last4, number_hash,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.institutionCode(), row.kind(), row.last4(), row.numberHash(), now, now);
    }

    private void insertStatement(StatementRow row, String now) {
        int inserted = Jdbc.update(connection,
                "INSERT INTO statement (id, document_id, ordinal, account_id, kind, parser_id,"
                        + " period_from, period_to, reconciliation, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.documentId(), row.ordinal(), row.accountId(), row.kind(), row.parserId(),
                row.periodFrom(), row.periodTo(), row.reconciliation(), now, now);
        if (inserted == 0) {
            // A document that was soft-deleted and is imported again gets its statement back.
            Jdbc.execute(connection,
                    "UPDATE statement SET deleted_at = NULL, updated_at = ?, version = version + 1"
                            + " WHERE id = ? AND deleted_at IS NOT NULL",
                    now, row.id());
        }
    }

    private void insertFigure(FigureRow row, String now) {
        Jdbc.execute(connection,
                "INSERT INTO statement_figure (id, statement_id, name, amount, currency, page, line,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.statementId(), row.name(), row.amount(), row.currency(), row.page(), row.line(),
                now, now);
    }

    private void insertPosition(PositionRow row, String now) {
        Jdbc.execute(connection,
                "INSERT INTO portfolio_position (id, statement_id, ordinal, kind, label, quantity, unit_price,"
                        + " acquired_on, amount, currency, page, line, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.statementId(), row.ordinal(), row.kind(), row.label(), row.quantity(),
                row.unitPrice(), row.acquiredOn(), row.amount(), row.currency(), row.page(), row.line(), now,
                now);
    }

    private int insertMovement(MovementRow row, String now) {
        return Jdbc.update(connection,
                "INSERT INTO movement (id, account_id, booking_date, amount, currency, description_key,"
                        + " occurrence, identity_key, type, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.accountId(), row.bookingDate(), row.amount(), row.currency(), row.descriptionKey(),
                row.occurrence(), row.identityKey(), row.type(), now, now);
    }

    private void insertSource(MovementSourceRow row, String now) {
        Jdbc.execute(connection,
                "INSERT INTO movement_source (id, movement_id, statement_id, row_ordinal, page, line,"
                        + " description, balance_after, balance_currency, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                row.id(), row.movementId(), row.statementId(), row.rowOrdinal(), row.page(), row.line(),
                row.description(), row.balanceAfter(), row.balanceCurrency(), now, now);
    }
}
