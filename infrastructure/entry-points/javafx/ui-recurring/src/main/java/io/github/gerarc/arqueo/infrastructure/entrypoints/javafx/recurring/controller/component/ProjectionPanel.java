package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringMapperConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.function.IntConsumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The projected balance: a toggle for the horizon (30, 60, 90, 180 or 360 days) over a line chart. */
public final class ProjectionPanel {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public ProjectionPanel(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    /** Builds the panel; {@code onHorizon} gets the horizon (days) the user picks. */
    public VBox build(ProjectionVm projection, Currency currency, IntConsumer onHorizon) {
        SegmentedToggle<Integer> horizons = new SegmentedToggle<>(RecurringMapperConstants.HORIZONS,
                days -> messages.get("recurring.horizon", days));
        horizons.setSelected(projection.horizonDays());
        horizons.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null && chosen != projection.horizonDays()) {
                onHorizon.accept(chosen);
            }
        });
        VBox panel = new VBox(S, horizons);
        if (!projection.points().isEmpty()) {
            Label from = new MutedLabel(messages.get("recurring.from",
                    formats.date(projection.points().getFirst().date())));
            from.setWrapText(true);
            panel.getChildren().add(from);
        }
        panel.getChildren().add(chart(projection, currency));
        return panel;
    }

    private LineChartView chart(ProjectionVm projection, Currency currency) {
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"),
                messages.get("recurring.axis.balance"), formats::date,
                (series, date, value) -> messages.get("summary.tooltip.line", series, formats.date(date),
                        money.format(BigDecimal.valueOf(value), currency)));
        chart.setSeries(List.of(new LineChartViewSeries(messages.get("recurring.series.projected"),
                projection.points().stream().map(point -> new Point(point.date(), point.value())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }
}
