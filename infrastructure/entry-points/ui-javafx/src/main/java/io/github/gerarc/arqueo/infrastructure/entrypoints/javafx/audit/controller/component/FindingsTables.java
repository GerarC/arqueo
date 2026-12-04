package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.DuplicateVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.FlaggedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.JumpVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditViewsControllerConstants.TABLE_HEIGHT;

/** The tables about movements the audit flags: balance jumps, possible duplicates and flagged movements. */
public final class FindingsTables {

    private final Messages messages;

    public FindingsTables(Messages messages) {
        this.messages = messages;
    }

    public DataTable<JumpVm> jumps(List<JumpVm> rows) {
        DataTable<JumpVm> table = new DataTable<JumpVm>()
                .column(messages.get("audit.column.date"), JumpVm::dateText)
                .column(messages.get("audit.column.account"), JumpVm::accountLabel)
                .column(messages.get("audit.column.description"), JumpVm::description)
                .column(messages.get("audit.column.expected"), JumpVm::expectedText, ColumnOption.RIGHT)
                .column(messages.get("audit.column.printed"), JumpVm::printedText, ColumnOption.RIGHT)
                .column(messages.get("audit.column.difference"), JumpVm::differenceText, ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.jumps"), null);
        return fill(table, rows);
    }

    public DataTable<DuplicateVm> duplicates(List<DuplicateVm> rows) {
        DataTable<DuplicateVm> table = new DataTable<DuplicateVm>()
                .column(messages.get("audit.column.date"), DuplicateVm::dateText)
                .column(messages.get("audit.column.account"), DuplicateVm::accountLabel)
                .column(messages.get("audit.column.description"), DuplicateVm::description)
                .column(messages.get("audit.column.amount"), DuplicateVm::amountText, ColumnOption.RIGHT)
                .formattedColumn(messages.get("audit.column.times"), DuplicateVm::count, String::valueOf,
                        ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.duplicates"), null);
        return fill(table, rows);
    }

    public DataTable<FlaggedVm> flagged(List<FlaggedVm> rows) {
        DataTable<FlaggedVm> table = new DataTable<FlaggedVm>()
                .column(messages.get("audit.column.date"), FlaggedVm::dateText)
                .column(messages.get("audit.column.account"), FlaggedVm::accountLabel)
                .column(messages.get("audit.column.description"), FlaggedVm::description)
                .column(messages.get("audit.column.type"), FlaggedVm::typeText)
                .column(messages.get("audit.column.amount"), FlaggedVm::amountText, ColumnOption.RIGHT)
                .placeholder(messages.get("audit.empty.flagged"), null);
        return fill(table, rows);
    }

    private static <T> DataTable<T> fill(DataTable<T> table, List<T> rows) {
        table.setItems(rows);
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }
}
