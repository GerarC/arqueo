package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.CalendarHeatMap;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ScrollPane;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourControllerConstants.CHART_HEIGHT;

/** The charts of the behaviour view: spending by weekday, the two fortnights and one calendar per year. */
public final class BehaviourCharts {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public BehaviourCharts(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node weekday(BehaviourVm behaviour, Currency currency) {
        BarChartView chart = new BarChartView(messages.get("behaviour.axis.weekday"),
                messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money.format(value, currency)));
        chart.setSeries(List.of(new BarChartViewSeries(messages.get("behaviour.series.spent"),
                behaviour.weekdays().stream().map(day -> new Bar(day.label(), day.spent())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    public Node fortnights(BehaviourVm behaviour, Currency currency) {
        String first = messages.get("behaviour.fortnight.first") + ": "
                + money.format(behaviour.firstFortnight(), currency);
        String second = messages.get("behaviour.fortnight.second") + ": "
                + money.format(behaviour.secondFortnight(), currency);
        PieChart chart = new PieChart(FXCollections.observableArrayList(
                new PieChart.Data(first, behaviour.firstFortnight()),
                new PieChart.Data(second, behaviour.secondFortnight())));
        chart.setLegendVisible(true);
        chart.setLabelsVisible(false);
        chart.setAnimated(false);
        double total = behaviour.firstFortnight() + behaviour.secondFortnight();
        for (PieChart.Data slice : chart.getData()) {
            String share = total <= 0 ? "0" : String.valueOf(Math.round(slice.getPieValue() * 100 / total));
            String text = slice.getName() + " (" + share + " %)";
            // A slice gets its node when the chart is laid out, not when the data is added.
            if (slice.getNode() != null) {
                QuickTooltip.install(slice.getNode(), text);
            }
            slice.nodeProperty().addListener((observable, previous, node) -> {
                if (node != null) {
                    QuickTooltip.install(node, text);
                }
            });
        }
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    public Node calendar(YearVm year) {
        Map<LocalDate, Cell> cells = new HashMap<>();
        for (HeatCellVm cell : year.cells()) {
            cells.put(cell.date(), new Cell(cell.level(), cell.tooltip()));
        }
        CalendarHeatMap map = new CalendarHeatMap(year.year(), cells,
                month -> month.getDisplayName(TextStyle.SHORT, formats.formatLocale()),
                this::weekdayInitial,
                date -> messages.get("behaviour.tooltip.noSpending", formats.dateWithWeekday(date)));
        ScrollPane scroll = new ScrollPane(map);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("arqueo-summary");
        return scroll;
    }

    /** The one-letter name of a day of the week, as people write it in the language of the window. */
    private String weekdayInitial(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> messages.get("behaviour.weekday.monday");
            case TUESDAY -> messages.get("behaviour.weekday.tuesday");
            case WEDNESDAY -> messages.get("behaviour.weekday.wednesday");
            case THURSDAY -> messages.get("behaviour.weekday.thursday");
            case FRIDAY -> messages.get("behaviour.weekday.friday");
            case SATURDAY -> messages.get("behaviour.weekday.saturday");
            case SUNDAY -> messages.get("behaviour.weekday.sunday");
        };
    }
}
