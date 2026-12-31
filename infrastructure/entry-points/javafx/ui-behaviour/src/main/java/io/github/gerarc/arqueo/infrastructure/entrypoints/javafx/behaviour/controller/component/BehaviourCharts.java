package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourChartsConstants.SCROLLBAR_ROOM;
import javafx.geometry.Insets;
import java.util.function.Consumer;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.CalendarHeatMap;
import io.github.gerarc.arqueo.uikit.component.organism.DonutChart;
import io.github.gerarc.arqueo.uikit.component.organism.model.DonutSlice;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Currency;
import java.util.HashMap;
import java.util.ArrayList;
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
        chart.setHighlightPeak(true);
        chart.setSeries(List.of(new BarChartViewSeries(messages.get("behaviour.series.spent"),
                behaviour.weekdays().stream().map(day -> new Bar(day.label(), day.spent())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    /** The two halves of the month as a ring with the total of the month in the centre. */
    public Node fortnights(BehaviourVm behaviour, Currency currency) {
        double total = behaviour.firstFortnight() + behaviour.secondFortnight();
        List<DonutSlice> slices = new ArrayList<>();
        slices.add(slice(messages.get("behaviour.fortnight.first"), behaviour.firstFortnight(), total, currency, 0));
        slices.add(slice(messages.get("behaviour.fortnight.second"), behaviour.secondFortnight(), total, currency, 1));
        DonutChart chart = new DonutChart();
        chart.setSlices(slices, money.format(total, currency), messages.get("behaviour.kpi.total"));
        return chart;
    }

    private DonutSlice slice(String name, double value, double total, Currency currency, int index) {
        String share = total <= 0 ? "0 %" : String.format(formats.formatLocale(), "%.1f %%", value * 100 / total);
        return new DonutSlice(name, share, name + ": " + money.format(value, currency) + " (" + share + ")", value,
                List.of(SeriesStyle.classes(null, index)));
    }

    public Node calendar(YearVm year, Consumer<LocalDate> openDay) {
        Map<LocalDate, Cell> cells = new HashMap<>();
        for (HeatCellVm cell : year.cells()) {
            cells.put(cell.date(), new Cell(cell.level(), cell.tooltip()));
        }
        CalendarHeatMap map = new CalendarHeatMap(year.year(), cells,
                month -> month.getDisplayName(TextStyle.SHORT, formats.formatLocale()),
                this::weekdayInitial,
                date -> messages.get("behaviour.tooltip.noSpending", formats.dateWithWeekday(date)));
        map.setOnDayChosen(openDay);
        // Room for the scroll bar a narrow window adds, so it does not cover the legend.
        map.setPadding(new Insets(0, 0, SCROLLBAR_ROOM, 0));
        ScrollPane scroll = new ScrollPane(map);
        // The squares grow to the width of the card, so the year does not leave half of it empty.
        scroll.viewportBoundsProperty().addListener((_, _, bounds) -> map.fit(bounds.getWidth()));
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("uk-page-scroll");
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
