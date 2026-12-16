package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HistoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import javafx.scene.Node;

import java.util.Currency;
import java.util.List;
import java.util.function.ToDoubleFunction;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.CHART_HEIGHT;

/** The evolution of the portfolio: the total, the shares and the funds at each statement date. */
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
        Currency currency = portfolio.currency();
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money.format(value, currency)));
        chart.setSeries(List.of(
                series("portfolio.series.total", portfolio, HistoryVm::total),
                series("portfolio.series.equity", portfolio, HistoryVm::equity),
                series("portfolio.series.funds", portfolio, HistoryVm::funds)));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private LineChartViewSeries series(String nameKey, PortfolioVm portfolio, ToDoubleFunction<HistoryVm> value) {
        return new LineChartViewSeries(messages.get(nameKey), portfolio.history().stream()
                .map(point -> new Point(point.date(), value.applyAsDouble(point))).toList());
    }
}
