package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;

import java.time.YearMonth;
import java.util.Currency;
import java.util.List;
import java.util.function.BiConsumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CHART_HEIGHT;

/** The three charts of the summary: monthly bars, daily lines and the balance of every account. */
public final class FlowCharts {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;
    private final BiConsumer<YearMonth, FlowKind> onMonthChosen;

    /** @param onMonthChosen runs with the month and the kind of bar clicked (income, expense, or null for net) */
    public FlowCharts(Messages messages, DisplayFormats formats, MoneyFormat money,
            BiConsumer<YearMonth, FlowKind> onMonthChosen) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
        this.onMonthChosen = onMonthChosen;
    }

    public Node monthly(SummaryVm summary, Currency currency) {
        BarChartView chart = new BarChartView(messages.get("summary.axis.month"), messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money.format(value, currency)));
        chart.setSeries(List.of(
                new BarChartViewSeries(messages.get("summary.series.income"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.income())).toList(), Tone.SUCCESS),
                new BarChartViewSeries(messages.get("summary.series.expense"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.expense())).toList(), Tone.DANGER),
                new BarChartViewSeries(messages.get("summary.series.net"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.net())).toList(), Tone.NEUTRAL)));
        chart.setPrefHeight(CHART_HEIGHT);
        chart.setOnBarClicked((series, category) -> summary.months().stream()
                .filter(month -> month.label().equals(category)).findFirst()
                .ifPresent(month -> onMonthChosen.accept(month.month(), kindOf(series))));
        return chart;
    }

    private FlowKind kindOf(String series) {
        if (series.equals(messages.get("summary.series.income"))) {
            return FlowKind.INCOME;
        }
        return series.equals(messages.get("summary.series.expense")) ? FlowKind.EXPENSE : null;
    }

    public Node daily(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(List.of(
                new LineChartViewSeries(messages.get("summary.series.income"), summary.days().stream()
                        .map(day -> new Point(day.date(), day.income())).toList()),
                new LineChartViewSeries(messages.get("summary.series.expense"), summary.days().stream()
                        .map(day -> new Point(day.date(), day.expense())).toList())));
        return chart;
    }

    public Node positions(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(summary.positions().stream()
                .map(position -> new LineChartViewSeries(position.accountLabel(), position.points().stream()
                        .map(point -> new Point(point.date(), point.value())).toList()))
                .toList());
        return chart;
    }

    private LineChartView lineChart(Currency currency) {
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money.format(value, currency)));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }
}
