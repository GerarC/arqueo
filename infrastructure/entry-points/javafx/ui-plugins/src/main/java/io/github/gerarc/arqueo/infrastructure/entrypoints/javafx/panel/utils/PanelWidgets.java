package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateKind;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateSpec;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AllFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.QueryFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SortBy;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartKind;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.TableSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ValueFormat;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSize;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.COVERAGE_ROWS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.FLOW_MONTHS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.ID_BALANCE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.ID_BUDGETS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.ID_COVERAGE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.ID_DOCUMENTS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.ID_FLOW;

/**
 * The widgets Arqueo itself offers in "My panel". They are described exactly like the widgets of a plugin (a spec over
 * the data catalog), so the panel draws them with the same code and they show how a plugin would do it. Amounts are read
 * in one currency; they are never added across currencies.
 */
public final class PanelWidgets {

    private PanelWidgets() {
    }

    public static List<BoundWidget> builtIn(Messages messages, Currency currency, LocalDate today,
            Function<DataQuery, DataRows> data) {
        QueryFilter inCurrency = new CompareFilter("currency", Operator.EQ, currency.getCurrencyCode());
        LocalDate thisMonth = today.withDayOfMonth(1);
        DataQuery latestMonth = new DataQuery("summary", Optional.of(inCurrency),
                List.of("month", "income", "expense", "net"), List.of(), List.of(), List.of(new SortBy("month", true)),
                1, 0);
        DataQuery lastMonths = new DataQuery("summary", Optional.of(new AllFilter(List.of(inCurrency,
                new CompareFilter("month", Operator.GE, thisMonth.minusMonths(FLOW_MONTHS - 1L))))),
                List.of("month", "net"), List.of(), List.of(), List.of(new SortBy("month", false)), 0, 0);
        DataQuery exceeded = count("budget", new AllFilter(List.of(inCurrency,
                new CompareFilter("month", Operator.EQ, thisMonth), new CompareFilter("status", Operator.EQ, "EXCEEDED"))));
        DataQuery coverage = new DataQuery("coverage", Optional.empty(), List.of("kind", "from", "to"), List.of(),
                List.of(), List.of(new SortBy("from", true)), COVERAGE_ROWS, 0);
        return List.of(
                bound(ID_BALANCE, messages.get("panel.widget.balance"), WidgetSize.MEDIUM,
                        new TableSpec(latestMonth, List.of("month", "income", "expense", "net")), data),
                bound(ID_FLOW, messages.get("panel.widget.flow"), WidgetSize.MEDIUM,
                        new ChartSpec(ChartKind.BAR, lastMonths, "month", "net"), data),
                bound(ID_BUDGETS, messages.get("panel.widget.budgets"), WidgetSize.SMALL,
                        new KpiSpec(exceeded, "n", messages.get("panel.widget.budgets.label"), ValueFormat.NUMBER), data),
                bound(ID_COVERAGE, messages.get("panel.widget.coverage"), WidgetSize.MEDIUM,
                        new TableSpec(coverage, List.of("kind", "from", "to")), data),
                bound(ID_DOCUMENTS, messages.get("panel.widget.documents"), WidgetSize.SMALL,
                        new KpiSpec(count("document", null), "n", messages.get("panel.widget.documents.label"),
                                ValueFormat.NUMBER), data));
    }

    private static DataQuery count(String entity, QueryFilter filter) {
        return new DataQuery(entity, Optional.ofNullable(filter), List.of(), List.of(),
                List.of(new AggregateSpec(AggregateKind.COUNT, Optional.empty(), "n")), List.of(), 0, 0);
    }

    private static BoundWidget bound(String id, String title, WidgetSize size,
            io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSpec spec, Function<DataQuery, DataRows> data) {
        return new BoundWidget(new WidgetContribution(id, title, size, spec), data);
    }
}
