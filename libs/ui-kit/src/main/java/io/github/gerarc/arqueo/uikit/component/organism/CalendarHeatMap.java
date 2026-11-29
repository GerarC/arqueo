package io.github.gerarc.arqueo.uikit.component.organism;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.Map;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

/**
 * The days of one calendar year as a grid of small squares: one column per week, one row per day of the week
 * (Monday on top), and a month name above the week each month starts. The colour of a square is one of
 * {@link #LEVELS} steps chosen by the caller (0 is "nothing"); the colours come from the theme.
 */
public final class CalendarHeatMap extends GridPane {

    /** How many steps the colour scale has, from 0 (nothing) to the last one (the most). */
    public static final int LEVELS = 5;

    private static final double CELL = 13;
    private static final int DAYS_IN_WEEK = 7;
    private static final int MONTH_LABEL_SPAN = 4;

    /** What one day shows: its colour step and the tooltip text. */
    public record Cell(int level, String tooltip) {
    }

    /**
     * Builds the map of a year.
     *
     * @param year       the calendar year
     * @param cells      what to show for the days that have data; the other days show level 0 and no tooltip
     * @param monthLabel the short name of a month
     */
    public CalendarHeatMap(int year, Map<LocalDate, Cell> cells, Function<Month, String> monthLabel) {
        getStyleClass().add("uk-heat-map");
        setHgap(3);
        setVgap(3);
        setPadding(new Insets(4, 0, 4, 0));
        LocalDate first = LocalDate.of(year, 1, 1);
        int offset = first.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        int days = first.lengthOfYear();
        for (int index = 0; index < days; index++) {
            LocalDate date = first.plusDays(index);
            int position = index + offset;
            int column = position / DAYS_IN_WEEK;
            int row = position % DAYS_IN_WEEK + 1;
            Cell cell = cells.get(date);
            int level = cell == null ? 0 : Math.max(0, Math.min(cell.level(), LEVELS - 1));
            Region square = new Region();
            square.getStyleClass().addAll("uk-heat-cell", "uk-heat-" + level);
            square.setMinSize(CELL, CELL);
            square.setPrefSize(CELL, CELL);
            if (cell != null) {
                Tooltip.install(square, new Tooltip(cell.tooltip()));
            }
            add(square, column, row);
            if (date.getDayOfMonth() == 1) {
                Label label = new Label(monthLabel.apply(date.getMonth()));
                label.getStyleClass().add("uk-muted");
                add(label, column, 0, MONTH_LABEL_SPAN, 1);
            }
        }
    }
}
