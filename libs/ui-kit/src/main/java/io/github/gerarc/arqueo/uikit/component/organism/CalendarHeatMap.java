package io.github.gerarc.arqueo.uikit.component.organism;

import java.util.function.Consumer;
import javafx.scene.input.KeyCode;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.component.organism.utils.FocusTooltip;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CalendarHeatMapConstants.*;

/**
 * The days of one calendar year as a grid of small squares: one column per week, one row per day of the week
 * (Monday on top, with the short name of every day on the left), and a month name above the week each
 * month starts. The colour of a square is one of LEVELS steps chosen by the caller (0 is "nothing"); the
 * colours come from the theme. Every square has a tooltip, also the days with nothing, and a legend under the grid
 * shows the steps from "less" to "more".
 *
 * <p>From the keyboard the map is one stop: the arrow keys move by day (up and down) and by week (left and right), Home
 * and End go to the first and last day, Page Up and Page Down by a month; the day reached is read out and its tooltip
 * opens beside it.
 */
public final class CalendarHeatMap extends GridPane {

    private final int year;
    private final Map<LocalDate, Region> squares = new HashMap<>();
    private final Map<LocalDate, String> texts = new HashMap<>();
    private final Function<LocalDate, String> emptyTooltip;
    private final FocusTooltip focusTip = new FocusTooltip();
    private final List<Label> weekdayLabels = new ArrayList<>();
    private final int weeks;
    private LocalDate current;
    private boolean reading;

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
        this.year = year;
        this.emptyTooltip = emptyTooltip;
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
            weekdayLabels.add(label);
            add(label, 0, day.getValue());
        }
        LocalDate first = LocalDate.of(year, 1, 1);
        int offset = first.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        int days = first.lengthOfYear();
        weeks = columnsOfYear(offset, days);
        for (int index = 0; index < days; index++) {
            LocalDate date = first.plusDays(index);
            int position = index + offset;
            int column = position / DAYS_IN_WEEK + FIRST_WEEK_COLUMN;
            int row = position % DAYS_IN_WEEK + 1;
            Cell cell = cells.get(date);
            int level = cell == null ? 0 : Math.max(0, Math.min(cell.level(), LEVELS - 1));
            Region square = square(level);
            String text = cell == null ? emptyTooltip.apply(date) : cell.tooltip();
            QuickTooltip.install(square, text);
            square.setAccessibleText(text);
            squares.put(date, square);
            texts.put(date, text);
            add(square, column, row);
            if (date.getDayOfMonth() == 1) {
                Label label = new Label(monthLabel.apply(date.getMonth()));
                label.getStyleClass().add("uk-muted");
                add(label, column, 0, MONTH_LABEL_SPAN, 1);
            }
        }
        add(legend(), FIRST_WEEK_COLUMN, DAYS_IN_WEEK + 1, columnsOfYear(offset, days), 1);

        current = LocalDate.now().getYear() == year ? LocalDate.now() : first;
        setFocusTraversable(true);
        addEventHandler(KeyEvent.KEY_PRESSED, this::keyPressed);
        getStyleClass().add("uk-chart-host");
        focusedProperty().addListener((observable, previous, focused) -> {
            if (Boolean.FALSE.equals(focused)) {
                reading = false;
                focusTip.hide();
                mark(null);
            }
        });
    }

    /** What happens when a day is clicked, or chosen with Enter. */
    public void setOnDayChosen(Consumer<LocalDate> handler) {
        squares.forEach((date, square) -> square.setOnMouseClicked(event -> handler.accept(date)));
        addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handler.accept(current);
                event.consume();
            }
        });
    }

    /**
     * Grows or shrinks the squares so the year fills the given width (never smaller than the default size nor bigger
     * than a comfortable one); the caller passes the width it has, and again when that changes.
     */
    public void fit(double availableWidth) {
        double names = weekdayLabels.isEmpty() ? 0 : weekdayLabels.getFirst().prefWidth(-1);
        double size = (availableWidth - names - weeks * getHgap() - getHgap()) / weeks;
        double side = Math.max(CELL, Math.min(MAX_CELL, Math.floor(size)));
        for (Region square : squares.values()) {
            square.setMinSize(side, side);
            square.setPrefSize(side, side);
            square.setMaxSize(side, side);
        }
        for (Label label : weekdayLabels) {
            label.setMinHeight(side);
            label.setPrefHeight(side);
            label.setMaxHeight(side);
        }
    }

    private static Region square(int level) {
        Region square = new Region();
        square.getStyleClass().addAll("uk-heat-cell", "uk-heat-" + level);
        square.setMinSize(CELL, CELL);
        square.setPrefSize(CELL, CELL);
        return square;
    }

    /** "Less ▢▢▢▢▢ More": what the colours mean, in the language of the caller. */
    private HBox legend() {
        HBox legend = new HBox(3);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(6, 0, 0, 0));
        Label less = new Label(KitTexts.get(KitText.HEAT_LESS));
        less.getStyleClass().add("uk-muted");
        Label more = new Label(KitTexts.get(KitText.HEAT_MORE));
        more.getStyleClass().add("uk-muted");
        legend.getChildren().add(less);
        for (int level = 0; level < LEVELS; level++) {
            legend.getChildren().add(square(level));
        }
        legend.getChildren().add(more);
        GridPane.setHalignment(legend, HPos.LEFT);
        return legend;
    }

    private static int columnsOfYear(int offset, int days) {
        return (offset + days - 1) / DAYS_IN_WEEK + 1;
    }

    private void keyPressed(KeyEvent event) {
        if (!reading && event.getCode().isArrowKey()) {
            // The first arrow key only starts reading, at the day the keyboard was left on: nothing moves.
            reading = true;
            reach(current);
            event.consume();
            return;
        }
        LocalDate next = switch (event.getCode()) {
            case UP -> current.minusDays(1);
            case DOWN -> current.plusDays(1);
            case LEFT -> current.minusDays(DAYS_IN_WEEK);
            case RIGHT -> current.plusDays(DAYS_IN_WEEK);
            case PAGE_UP -> current.minusMonths(1);
            case PAGE_DOWN -> current.plusMonths(1);
            case HOME -> LocalDate.of(year, 1, 1);
            case END -> LocalDate.of(year, 12, 31);
            default -> null;
        };
        if (next == null) {
            return;
        }
        event.consume();
        if (next.getYear() == year) {
            reach(next);
        }
    }

    /** Moves the keyboard position to a day: highlights it, reads it out and opens its tooltip. */
    private void reach(LocalDate date) {
        current = date;
        mark(date);
        String text = texts.getOrDefault(date, emptyTooltip.apply(date));
        setAccessibleText(text);
        focusTip.show(squares.get(date), text);
    }

    private void mark(LocalDate date) {
        squares.values().forEach(square -> square.getStyleClass().remove("uk-heat-focus"));
        if (date != null) {
            squares.get(date).getStyleClass().add("uk-heat-focus");
        }
    }
}
