package io.github.gerarc.arqueo.uikit.component.organism;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.CELL;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.DAYS_IN_WEEK;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.FIRST_WEEK_COLUMN;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.LEVELS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.MONTH_LABEL_SPAN;

import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.Map;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

/**
 * The days of one calendar year as a grid of small squares: one column per week, one row per day of the week
 * (Monday on top, with the short name of every day on the left), and a month name above the week each
 * month starts. The colour of a square is one of LEVELS steps chosen by the caller (0 is "nothing"); the
 * colours come from the theme. Every square has a tooltip, also the days with nothing.
 */
public final class CalendarHeatMap extends GridPane {

    /**
     * Builds the map of a year.
     *
     * @param year         the calendar year
     * @param cells        what to show for the days that have data; the other days show level 0
     * @param monthLabel   the short name of a month
     * @param weekdayLabel the short name of a day of the week
     * @param emptyTooltip the tooltip of a day that has no data
     */
    public CalendarHeatMap(int year, Map<LocalDate, Cell> cells, Function<Month, String> monthLabel,
            Function<DayOfWeek, String> weekdayLabel, Function<LocalDate, String> emptyTooltip) {
        getStyleClass().add("uk-heat-map");
        setHgap(3);
        setVgap(3);
        setPadding(new Insets(4, 0, 4, 0));
        for (DayOfWeek day : DayOfWeek.values()) {
            Label label = new Label(weekdayLabel.apply(day));
            label.getStyleClass().addAll("uk-muted", "uk-heat-weekday");
            label.setMinHeight(CELL);
            label.setPrefHeight(CELL);
            label.setMaxHeight(CELL);
            add(label, 0, day.getValue());
        }
        LocalDate first = LocalDate.of(year, 1, 1);
        int offset = first.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        int days = first.lengthOfYear();
        for (int index = 0; index < days; index++) {
            LocalDate date = first.plusDays(index);
            int position = index + offset;
            int column = position / DAYS_IN_WEEK + FIRST_WEEK_COLUMN;
            int row = position % DAYS_IN_WEEK + 1;
            Cell cell = cells.get(date);
            int level = cell == null ? 0 : Math.max(0, Math.min(cell.level(), LEVELS - 1));
            Region square = new Region();
            square.getStyleClass().addAll("uk-heat-cell", "uk-heat-" + level);
            square.setMinSize(CELL, CELL);
            square.setPrefSize(CELL, CELL);
            QuickTooltip.install(square, cell == null ? emptyTooltip.apply(date) : cell.tooltip());
            add(square, column, row);
            if (date.getDayOfMonth() == 1) {
                Label label = new Label(monthLabel.apply(date.getMonth()));
                label.getStyleClass().add("uk-muted");
                add(label, column, 0, MONTH_LABEL_SPAN, 1);
            }
        }
    }
}
