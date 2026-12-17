package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HistoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.Period;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.function.ToDoubleFunction;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.GAP;

/**
 * The evolution of the portfolio: the total, the shares and the funds at each statement date, over the last month,
 * the last year or everything, counted from the newest statement.
 */
public final class PortfolioChart {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public PortfolioChart(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node evolution(PortfolioVm portfolio) {
        StackPane holder = new StackPane();
        SegmentedToggle<Period> toggle = new SegmentedToggle<>(List.of(Period.values()), this::periodLabel);
        toggle.selectedProperty().addListener((observable, previous, period) -> {
            if (period != null) {
                holder.getChildren().setAll(chart(portfolio, period));
            }
        });
        toggle.setSelected(Period.TOTAL);
        holder.getChildren().setAll(chart(portfolio, Period.TOTAL));
        return new VBox(GAP, toggle, holder);
    }

    private Node chart(PortfolioVm portfolio, Period period) {
        List<HistoryVm> points = within(portfolio.history(), period);
        if (points.size() < 2) {
            return new MutedLabel(messages.get("portfolio.chart.noPoints"));
        }
        Currency currency = portfolio.currency();
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money.format(value, currency)));
        chart.setSeries(List.of(
                series("portfolio.series.total", points, HistoryVm::total),
                series("portfolio.series.equity", points, HistoryVm::equity),
                series("portfolio.series.funds", points, HistoryVm::funds)));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    /** The points from the cut date of the period up to the newest one. */
    private static List<HistoryVm> within(List<HistoryVm> history, Period period) {
        if (history.isEmpty() || period == Period.TOTAL) {
            return history;
        }
        LocalDate newest = history.getLast().date();
        LocalDate from = period == Period.MONTH ? newest.minusMonths(1) : newest.minusYears(1);
        return history.stream().filter(point -> !point.date().isBefore(from)).toList();
    }

    private String periodLabel(Period period) {
        return switch (period) {
            case MONTH -> messages.get("portfolio.period.month");
            case YEAR -> messages.get("portfolio.period.year");
            case TOTAL -> messages.get("portfolio.period.total");
        };
    }

    private LineChartViewSeries series(String nameKey, List<HistoryVm> points, ToDoubleFunction<HistoryVm> value) {
        return new LineChartViewSeries(messages.get(nameKey), points.stream()
                .map(point -> new Point(point.date(), value.applyAsDouble(point))).toList());
    }
}
