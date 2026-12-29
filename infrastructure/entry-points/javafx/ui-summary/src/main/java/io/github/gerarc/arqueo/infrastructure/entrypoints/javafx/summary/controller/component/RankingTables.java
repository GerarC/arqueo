package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.KindVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.RankedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;

import java.util.Currency;
import java.util.List;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CHART_HEIGHT;

/** The tables of the summary: volume by kind of movement and the largest outflows and inflows. */
public final class RankingTables {

    private final Messages messages;
    private final MoneyFormat money;
    private final Consumer<RankedVm> onMovementChosen;
    private final Consumer<FlowKind> onKindChosen;

    public RankingTables(Messages messages, MoneyFormat money, Consumer<RankedVm> onMovementChosen,
            Consumer<FlowKind> onKindChosen) {
        this.messages = messages;
        this.money = money;
        this.onMovementChosen = onMovementChosen;
        this.onKindChosen = onKindChosen;
    }

    public DataTable<RankedVm> ranked(List<RankedVm> rows, Currency currency) {
        DataTable<RankedVm> table = new DataTable<RankedVm>()
                .column(messages.get("summary.column.date"), RankedVm::dateText, ColumnOption.SINGLE_LINE)
                .column(messages.get("summary.column.account"), RankedVm::accountLabel, ColumnOption.PHONE_HIDDEN)
                .column(messages.get("summary.column.description"), RankedVm::description)
                .amountColumn(messages.get("summary.column.amount"), RankedVm::amount,
                        amount -> money.format(amount, currency))
                .placeholder(messages.get("summary.empty"), null);
        table.setItems(rows);
        table.setPrefHeight(CHART_HEIGHT);
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                onMovementChosen.accept(chosen);
            }
        });
        return table;
    }

    public DataTable<KindVm> kinds(SummaryVm summary, Currency currency) {
        DataTable<KindVm> table = new DataTable<KindVm>()
                .column(messages.get("summary.column.kind"), KindVm::kindLabel)
                .formattedColumn(messages.get("summary.column.movements"), KindVm::count, String::valueOf,
                        ColumnOption.RIGHT)
                .formattedColumn(messages.get("summary.column.volume"), KindVm::volume,
                        volume -> money.format(volume, currency), ColumnOption.RIGHT, ColumnOption.MONO)
                .placeholder(messages.get("summary.empty"), null);
        table.setItems(summary.kinds());
        table.setPrefHeight(CHART_HEIGHT);
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                onKindChosen.accept(chosen.kind());
            }
        });
        return table;
    }
}
