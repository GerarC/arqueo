package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.BankCostVm;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.scene.layout.VBox;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.BankCostTableConstants.HEADER_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.BankCostTableConstants.MAX_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.BankCostTableConstants.ROW_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.BankCostTableConstants.SPACING;

/** What the banks paid and charged, one row per year and account. */
public final class BankCostTable {

    private final Messages messages;

    public BankCostTable(Messages messages) {
        this.messages = messages;
    }

    public Card build(List<BankCostVm> rows) {
        DataTable<BankCostVm> table = new DataTable<BankCostVm>()
                .column(messages.get("bankCosts.column.year"), BankCostVm::year)
                .column(messages.get("bankCosts.column.account"), BankCostVm::account)
                .column(messages.get("bankCosts.column.interestEarned"), BankCostVm::interestEarned,
                        ColumnOption.RIGHT)
                .column(messages.get("bankCosts.column.investmentReturn"), BankCostVm::investmentReturn,
                        ColumnOption.RIGHT)
                .column(messages.get("bankCosts.column.interestCharged"), BankCostVm::interestCharged,
                        ColumnOption.RIGHT)
                .column(messages.get("bankCosts.column.fees"), BankCostVm::fees, ColumnOption.RIGHT)
                .column(messages.get("bankCosts.column.taxes"), BankCostVm::taxes, ColumnOption.RIGHT);
        table.setItems(rows);
        table.setPrefHeight(Math.min(HEADER_HEIGHT + rows.size() * ROW_HEIGHT, MAX_HEIGHT));
        MutedLabel note = new MutedLabel(messages.get("bankCosts.note"));
        note.setWrapText(true);
        return new Card(messages.get("bankCosts.card"), new VBox(SPACING, table, note));
    }
}
