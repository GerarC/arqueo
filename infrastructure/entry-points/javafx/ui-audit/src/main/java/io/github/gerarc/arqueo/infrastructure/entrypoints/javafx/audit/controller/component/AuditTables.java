package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.DocumentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.IssueVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.StatementVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;

import java.util.Comparator;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditViewsControllerConstants.TABLE_HEIGHT;

/** The tables about documents: statements, documents and the findings of their import. */
public final class AuditTables {

    private final Messages messages;

    public AuditTables(Messages messages) {
        this.messages = messages;
    }

    /** Statements; with figures it shows the balance chain (Reconciliation), without it the parser and hash. */
    public DataTable<StatementVm> statements(List<StatementVm> rows, boolean figures) {
        DataTable<StatementVm> table = new DataTable<StatementVm>()
                .column(messages.get("audit.column.period"), StatementVm::periodText, ColumnOption.SINGLE_LINE)
                .column(messages.get("audit.column.account"), StatementVm::accountLabel, ColumnOption.PRIMARY,
                        ColumnOption.SINGLE_LINE);
        if (figures) {
            // What the screen is for comes first; the account already says what kind of product it is.
            table.column(messages.get("audit.column.difference"), StatementVm::differenceText, ColumnOption.RIGHT)
                    .nodeColumn(messages.get("audit.column.reconciliation"),
                            row -> new Badge(row.reconciliationText(), row.reconciliationTone()),
                            Comparator.comparing(StatementVm::reconciliationText), StatementVm::reconciliationText, ColumnOption.PHONE_HIDDEN)
                    .column(messages.get("audit.column.opening"), StatementVm::openingText, ColumnOption.RIGHT,
                            ColumnOption.PHONE_HIDDEN)
                    .column(messages.get("audit.column.net"), StatementVm::netText, ColumnOption.RIGHT, ColumnOption.PHONE_HIDDEN)
                    .column(messages.get("audit.column.closing"), StatementVm::closingText, ColumnOption.RIGHT,
                            ColumnOption.PHONE_HIDDEN)
                    .nodeColumn(messages.get("audit.column.chain"),
                            row -> new Badge(row.chainText(), row.chainTone()),
                            Comparator.comparing(StatementVm::chainText), StatementVm::chainText, ColumnOption.PHONE_HIDDEN);
        } else {
            table.column(messages.get("audit.column.kind"), StatementVm::kindText, ColumnOption.SECONDARY)
                    .column(messages.get("audit.column.parser"), StatementVm::parserText, ColumnOption.SECONDARY)
                    .nodeColumn(messages.get("audit.column.reconciliation"),
                            row -> new Badge(row.reconciliationText(), row.reconciliationTone()),
                            Comparator.comparing(StatementVm::reconciliationText), StatementVm::reconciliationText);
        }
        table.placeholder(messages.get("audit.empty.statements"), null);
        return fill(table, rows);
    }

    public DataTable<DocumentVm> documents(List<DocumentVm> rows) {
        DataTable<DocumentVm> table = new DataTable<DocumentVm>()
                .column(messages.get("audit.column.hash"), DocumentVm::shaPrefix, ColumnOption.PRIMARY)
                .nodeColumn(messages.get("audit.column.status"), row -> new Badge(row.statusText(), row.statusTone()),
                        Comparator.comparing(DocumentVm::statusText))
                .column(messages.get("audit.column.parser"), DocumentVm::parserText)
                .formattedColumn(messages.get("audit.column.attempts"), DocumentVm::attempts, String::valueOf,
                        ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.documents"), null);
        return fill(table, rows);
    }

    public DataTable<IssueVm> issues(List<IssueVm> rows) {
        DataTable<IssueVm> table = new DataTable<IssueVm>()
                .column(messages.get("audit.column.hash"), IssueVm::shaPrefix)
                .nodeColumn(messages.get("audit.column.severity"),
                        row -> new Badge(row.severityText(), row.severityTone()),
                        Comparator.comparing(IssueVm::severityText))
                .column(messages.get("audit.column.issue"), IssueVm::text)
                .placeholder(messages.get("audit.empty.issues"), null);
        return fill(table, rows);
    }

    private static <T> DataTable<T> fill(DataTable<T> table, List<T> rows) {
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }
}
