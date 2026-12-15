package io.github.gerarc.arqueo.plugins.spendingoverview;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateKind;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateSpec;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Bucket;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.GroupBy;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SortBy;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.CalendarSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartKind;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ValueFormat;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSize;

import java.util.List;
import java.util.Optional;

/**
 * Widgets built from nothing but queries: how many movements are stored, the net of the latest month and the budgets
 * exceeded (from the {@code summary} and {@code budget} datasets), a heat map of the days with the most spending, and
 * the amount per month. No UI code, no permission beyond the {@code data:} scopes the queries read. The user adds them
 * to <em>My panel</em> from its Customize button. Spending is read in
 * one currency (COP here): amounts of different currencies are never added together.
 */
public final class SpendingOverviewPlugin implements ArqueoPlugin {

    private static final CompareFilter PESOS = new CompareFilter("currency", Operator.EQ, "COP");

    @Override
    public void register(PluginContext context) {
        context.contribute(new WidgetContribution("spending.count", "Stored movements", WidgetSize.SMALL,
                new KpiSpec(new DataQuery("movement", Optional.empty(), List.of(), List.of(),
                        List.of(new AggregateSpec(AggregateKind.COUNT, Optional.empty(), "n")), List.of(), 0, 0),
                        "n", "Movements", ValueFormat.NUMBER)));
        // Datasets of Arqueo are entities like any other: the monthly summary and the budgets (evaluated this month).
        context.contribute(new WidgetContribution("spending.net", "Net of the latest month", WidgetSize.SMALL,
                new KpiSpec(new DataQuery("summary", Optional.of(PESOS), List.of("net"), List.of(), List.of(),
                        List.of(new SortBy("month", true)), 1, 0), "net", "Net (COP)", ValueFormat.NUMBER)));
        context.contribute(new WidgetContribution("spending.exceeded", "Budgets exceeded", WidgetSize.SMALL,
                new KpiSpec(new DataQuery("budget", Optional.of(new CompareFilter("status", Operator.EQ, "EXCEEDED")),
                        List.of(), List.of(), List.of(new AggregateSpec(AggregateKind.COUNT, Optional.empty(), "n")),
                        List.of(), 0, 0), "n", "Exceeded this month", ValueFormat.NUMBER)));
        context.contribute(new WidgetContribution("spending.calendar", "Days with the most movement", WidgetSize.LARGE,
                new CalendarSpec(perDay(), "date", "total")));
        context.contribute(new WidgetContribution("spending.months", "Amount per month", WidgetSize.MEDIUM,
                new ChartSpec(ChartKind.BAR, perMonth(), "date", "total")));
    }

    private static DataQuery perDay() {
        return new DataQuery("movement", Optional.of(PESOS), List.of(), List.of(GroupBy.of("date")),
                List.of(new AggregateSpec(AggregateKind.SUM, Optional.of("amount"), "total")),
                List.of(new SortBy("date", false)), 0, 0);
    }

    private static DataQuery perMonth() {
        return new DataQuery("movement", Optional.of(PESOS), List.of(), List.of(new GroupBy("date", Bucket.MONTH)),
                List.of(new AggregateSpec(AggregateKind.SUM, Optional.of("amount"), "total")),
                List.of(new SortBy("date", false)), 0, 0);
    }
}
