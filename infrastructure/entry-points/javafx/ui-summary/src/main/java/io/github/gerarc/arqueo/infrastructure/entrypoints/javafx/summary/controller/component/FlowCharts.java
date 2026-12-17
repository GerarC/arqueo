package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.DayVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.PositionVm;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.AVERAGE_DAYS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.VISIBLE_POSITIONS;

/** The three charts of the summary: monthly bars, daily lines and the balance of every account. */
public final class FlowCharts {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;
    private final BiConsumer<YearMonth, FlowKind> onMonthChosen;
    /** The dates on the axis are short ("4 ene"); the tooltips keep the full date. */
    private final DateTimeFormatter axisDate;

    /** @param onMonthChosen runs with the month and the kind of bar clicked (income, expense, or null for net) */
    public FlowCharts(Messages messages, DisplayFormats formats, MoneyFormat money,
            BiConsumer<YearMonth, FlowKind> onMonthChosen) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
        this.onMonthChosen = onMonthChosen;
        this.axisDate = DateTimeFormatter.ofPattern("d MMM", formats.formatLocale());
    }

    public Node monthly(SummaryVm summary, Currency currency) {
        BarChartView chart = new BarChartView(messages.get("summary.axis.month"), messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money.format(value, currency)));
        chart.setSeries(List.of(
                new BarChartViewSeries(messages.get("summary.series.income"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.income())).toList(), Tone.SUCCESS),
                new BarChartViewSeries(messages.get("summary.series.expense"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.expense())).toList(), Tone.DANGER)));
        // The net of a month is a marker over its two bars, not a third bar that competes with them.
        chart.setMarkerSeries(new BarChartViewSeries(messages.get("summary.series.net"), summary.months().stream()
                .map(month -> new Bar(month.label(), month.net())).toList(), Tone.NEUTRAL));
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

    /** Income and expense as a 7-day average: a single day swings with every payday, the average shows the trend. */
    public Node daily(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(List.of(
                new LineChartViewSeries(messages.get("summary.series.incomeAverage"),
                        movingAverage(summary.days(), DayVm::income), Tone.SUCCESS),
                new LineChartViewSeries(messages.get("summary.series.expenseAverage"),
                        movingAverage(summary.days(), DayVm::expense), Tone.DANGER)));
        return chart;
    }

    /** For each day, the total of that day and the six before it (calendar days, with or without movements) over 7. */
    private static List<Point> movingAverage(List<DayVm> days, ToDoubleFunction<DayVm> value) {
        List<Point> points = new ArrayList<>(days.size());
        int from = 0;
        double sum = 0;
        for (int index = 0; index < days.size(); index++) {
            sum += value.applyAsDouble(days.get(index));
            while (days.get(from).date().isBefore(days.get(index).date().minusDays(AVERAGE_DAYS - 1))) {
                sum -= value.applyAsDouble(days.get(from++));
            }
            points.add(new Point(days.get(index).date(), sum / AVERAGE_DAYS));
        }
        return points;
    }

    /** The lines of the accounts, the five that move the most first and visible; the legend turns on the rest. */
    public Node positions(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(summary.positions().stream()
                .sorted(Comparator.comparingDouble(FlowCharts::reach).reversed())
                .map(position -> new LineChartViewSeries(position.accountLabel(), position.points().stream()
                        .map(point -> new Point(point.date(), point.value())).toList()))
                .toList());
        chart.showOnly(VISIBLE_POSITIONS);
        return chart;
    }

    /** The biggest balance, up or down, the account ever had. */
    private static double reach(PositionVm position) {
        return position.points().stream().mapToDouble(point -> Math.abs(point.value())).max().orElse(0);
    }

    private LineChartView lineChart(Currency currency) {
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                date -> axisDate.format(date), (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money.format(value, currency)));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }
}
