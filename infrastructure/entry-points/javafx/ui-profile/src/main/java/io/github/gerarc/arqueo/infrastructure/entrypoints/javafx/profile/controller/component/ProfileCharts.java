package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.component;

import java.util.UUID;
import java.util.Optional;
import java.util.function.Consumer;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.RankedBars;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import javafx.scene.Node;

import java.util.Currency;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.TOP_CATEGORIES;

/** The two charts of the profile: spending by category and net worth over time. */
public final class ProfileCharts {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public ProfileCharts(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    /** Horizontal bars, the biggest category first: category names are long and read badly under a vertical bar. */
    public Node categories(ProfileVm profile, Consumer<Optional<UUID>> open) {
        Currency currency = profile.currency();
        RankedBars bars = new RankedBars(value -> money.format(value, currency),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money.format(value, currency)));
        List<CategoryVm> top = profile.categories().stream().limit(TOP_CATEGORIES).toList();
        bars.setOnChosen(index -> open.accept(top.get(index).categoryId()));
        bars.setBars(messages.get("profile.series.spent"),
                top.stream().map(c -> new Bar(c.label(), c.amount())).toList());
        return bars;
    }

    public Node netWorth(ProfileVm profile) {
        Currency currency = profile.currency();
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money.format(value, currency)));
        chart.setSeries(List.of(
                new LineChartViewSeries(messages.get("profile.series.netWorth"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.netWorth())).toList()),
                new LineChartViewSeries(messages.get("profile.series.assets"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.assets())).toList()),
                new LineChartViewSeries(messages.get("profile.series.debts"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.debts())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }
}
