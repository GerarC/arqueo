package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.repository;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TermRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.DetailRow;
import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.*;

import java.time.Instant;

/**
 * Writes the extracted facts of one statement. Facts are insert-only: re-writing the same statement adds no row.
 * The caller owns the transaction.
 */
public final class StatementWriter {

    private final Handle handle;

    public StatementWriter(Handle handle) {
        this.handle = handle;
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
        insertExtras(rows, now);
        return new ImportCounts(created, matched);
    }

    /**
     * Replaces the figures and positions of a stored statement. A figure the new reading no longer has is soft
     * deleted; movements are not touched.
     */
    public void replaceFigures(StatementRows rows, Instant at) {
        String now = at.toString();
        String statementId = rows.statement().id();
        handle.execute("UPDATE statement_figure SET deleted_at = ?, updated_at = ?, version = version + 1"
                + " WHERE statement_id = ? AND deleted_at IS NULL", now, now, statementId);
        for (FigureRow row : rows.figures()) {
            handle.execute("INSERT INTO statement_figure (id, statement_id, name, amount, currency, page, line,"
                    + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)"
                    + " ON CONFLICT(statement_id, name) DO UPDATE SET amount = excluded.amount,"
                    + " currency = excluded.currency, page = excluded.page, line = excluded.line,"
                    + " deleted_at = NULL, updated_at = excluded.updated_at, version = statement_figure.version + 1",
                    row.id(), row.statementId(), row.name(), row.amount(), row.currency(), row.page(), row.line(),
                    now, now);
        }
        handle.execute("DELETE FROM portfolio_position WHERE statement_id = ?", statementId);
        for (PositionRow position : rows.positions()) {
            insertPosition(position, now);
        }
        handle.execute("DELETE FROM movement_detail WHERE movement_source_id IN"
                + " (SELECT id FROM movement_source WHERE statement_id = ?)", statementId);
        handle.execute("DELETE FROM statement_term WHERE statement_id = ?", statementId);
        insertExtras(rows, now);
    }

    private void insertExtras(StatementRows rows, String now) {
        for (DetailRow row : rows.details()) {
            handle.execute("INSERT INTO movement_detail (movement_source_id, installment, installments,"
                            + " pending_amount, pending_currency, monthly_rate, annual_rate, created_at, updated_at,"
                            + " version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                    row.sourceId(), row.installment(), row.installments(), row.pendingAmount(), row.pendingCurrency(),
                    row.monthlyRate(), row.annualRate(), now, now);
        }
        for (TermRow row : rows.terms()) {
            handle.execute("INSERT INTO statement_term (statement_id, kind, detail, value, page, line, created_at,"
                            + " updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING",
                    row.statementId(), row.kind(), row.detail(), row.value(), row.page(), row.line(), now, now);
        }
    }

    private void insertAccount(AccountRow row, String now) {
        handle.execute("INSERT INTO account (id, institution_code, kind, last4, number_hash,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.institutionCode(), row.kind(), row.last4(), row.numberHash(), now, now);
    }

    private void insertStatement(StatementRow row, String now) {
        int inserted = handle.execute("INSERT INTO statement (id, document_id, ordinal, account_id, kind, parser_id,"
                        + " period_from, period_to, reconciliation, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.documentId(), row.ordinal(), row.accountId(), row.kind(), row.parserId(), row.periodFrom(), row.periodTo(), row.reconciliation(), now, now);
        if (inserted == 0) {
            // A document that was soft-deleted and is imported again gets its statement back.
            handle.execute("UPDATE statement SET deleted_at = NULL, updated_at = ?, version = version + 1"
                            + " WHERE id = ? AND deleted_at IS NOT NULL", now, row.id());
        }
    }

    private void insertFigure(FigureRow row, String now) {
        handle.execute("INSERT INTO statement_figure (id, statement_id, name, amount, currency, page, line,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.statementId(), row.name(), row.amount(), row.currency(), row.page(), row.line(), now, now);
    }

    private void insertPosition(PositionRow row, String now) {
        handle.execute("INSERT INTO portfolio_position (id, statement_id, ordinal, kind, label, quantity, unit_price,"
                        + " cost_price, acquired_on, amount, currency, page, line, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.statementId(), row.ordinal(), row.kind(), row.label(), row.quantity(), row.unitPrice(), row.costPrice(), row.acquiredOn(), row.amount(), row.currency(), row.page(), row.line(), now, now);
    }

    private int insertMovement(MovementRow row, String now) {
        return handle.execute("INSERT INTO movement (id, account_id, booking_date, amount, currency, description_key,"
                        + " occurrence, identity_key, type, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.accountId(), row.bookingDate(), row.amount(), row.currency(), row.descriptionKey(), row.occurrence(), row.identityKey(), row.type(), now, now);
    }

    private void insertSource(MovementSourceRow row, String now) {
        handle.execute("INSERT INTO movement_source (id, movement_id, statement_id, row_ordinal, page, line,"
                        + " description, balance_after, balance_currency, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1) ON CONFLICT DO NOTHING", row.id(), row.movementId(), row.statementId(), row.rowOrdinal(), row.page(), row.line(), row.description(), row.balanceAfter(), row.balanceCurrency(), now, now);
    }
}
