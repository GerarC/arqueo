package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.DASH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.TABLE_HEADER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.TABLE_MIN_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.TABLE_ROW;

/** The table of positions: shares, funds and cash, with the cost, the gain and the share of the total. */
public final class HoldingsTable {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public HoldingsTable(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public DataTable<HoldingVm> build(PortfolioVm portfolio) {
        return build(portfolio.currency(), portfolio.holdings());
    }

    public DataTable<HoldingVm> build(Currency currency, List<HoldingVm> holdings) {
        DataTable<HoldingVm> table = new DataTable<HoldingVm>()
                .column(messages.get("portfolio.column.kind"), HoldingVm::kindLabel)
                .column(messages.get("portfolio.column.name"), HoldingVm::label)
                .column(messages.get("portfolio.column.acquired"),
                        h -> h.acquiredOn() == null ? DASH : formats.date(h.acquiredOn()))
                .column(messages.get("portfolio.column.quantity"), h -> quantity(h.quantity()), ColumnOption.RIGHT)
                .column(messages.get("portfolio.column.costPrice"), priced(HoldingVm::costPrice, currency),
                        ColumnOption.RIGHT, ColumnOption.MONO)
                .column(messages.get("portfolio.column.price"), priced(HoldingVm::unitPrice, currency),
                        ColumnOption.RIGHT, ColumnOption.MONO)
                .amountColumn(messages.get("portfolio.column.value"), HoldingVm::value,
                        value -> money.format(value, currency))
                .column(messages.get("portfolio.column.gain"), priced(HoldingVm::gain, currency),
                        ColumnOption.RIGHT, ColumnOption.MONO)
                .column(messages.get("portfolio.column.gainPercent"),
                        h -> h.gainPercent() == null ? DASH : percent(formats, h.gainPercent()), ColumnOption.RIGHT)
                .column(messages.get("portfolio.column.share"), h -> percent(formats, h.share()), ColumnOption.RIGHT)
                .placeholder(messages.get("portfolio.empty"), null);
        table.setItems(holdings);
        table.setPrefHeight(Math.max(TABLE_MIN_HEIGHT, TABLE_HEADER + TABLE_ROW * holdings.size()));
        return table;
    }

    /** A percentage with one decimal and the percent sign, in the format of the window. */
    static String percent(DisplayFormats formats, BigDecimal value) {
        return String.format(formats.formatLocale(), "%.1f %%", value);
    }

    private Function<HoldingVm, String> priced(Function<HoldingVm, BigDecimal> value, Currency currency) {
        return holding -> value.apply(holding) == null ? DASH : money.format(value.apply(holding), currency);
    }

    private static String quantity(BigDecimal quantity) {
        return quantity == null ? DASH : quantity.stripTrailingZeros().toPlainString();
    }
}
