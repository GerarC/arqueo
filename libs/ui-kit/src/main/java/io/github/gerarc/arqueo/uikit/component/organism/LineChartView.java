package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartHit;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewTooltipFormatter;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CompactNumbers;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import io.github.gerarc.arqueo.uikit.component.organism.utils.StyleKeeper;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.DOT_RADIUS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.LEGEND_SIDE_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.MANY_SERIES;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.NARROW_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.MAX_POINTS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.MAX_ROWS_IN_TOOLTIP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.TOOLTIP_OFFSET;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A line chart over dates that stays readable with many lines (one per account, for example).
 *
 * <ul>
 *   <li>Pointing at the chart highlights the line nearest to the pointer and fades the others; the tooltip names that
 *       line and its value on the nearest day (with few lines it lists all of them).
 *   <li>The legend works as a control: pointing at an entry highlights its line, clicking it hides or shows the line
 *       (at least one line always stays).
 *   <li>Colours repeat after the palette, with a dash pattern, so no two lines look the same.
 * </ul>
 *
 * The x axis is a number axis in epoch days shown as dates. The axis titles are not drawn (the panel that holds the
 * chart says what it measures) but are kept as the accessible names of the axes; the value axis uses short labels.
 *
 * <p>With no lines it says so ({@link #setEmptyText}); a chart whose lines have a single point each draws that point as
 * a dot. From the keyboard the chart is one stop: Left and Right move from day to day, Up and Down from line to line,
 * Home and End go to the first and last day; the value reached is read out and its tooltip opens.
 */
public final class LineChartView extends VBox {

    private final NumberAxis xAxis = new NumberAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
    private final ChartLegend legend = new ChartLegend();
    private final VBox legendTop = new VBox();
    private final ScrollPane legendSide = new ScrollPane();
    private final LineChartViewTooltipFormatter tooltip;
    private final Tooltip hover = new Tooltip();
    private final Set<Integer> hidden = new HashSet<>();
    /** The position, in {@link #lines}, of the series the chart has in the same position of its own data. */
    private final List<Integer> shownIndexes = new ArrayList<>();
    private List<LineChartViewSeries> lines = List.of();
    private int emphasized = -1;
    private final Label empty = new Label(KitTexts.get(KitText.NO_DATA));
    /** The days that have a point in some visible line, in order; the keyboard moves along them. */
    private List<Long> days = List.of();
    private int dayCursor = -1;
    private int lineCursor;
    private boolean reading;
    private final Pane overlay = new Pane();
    private final Line guide = new Line();
    private final Circle dot = new Circle(DOT_RADIUS);
    private double lastScreenX = Double.NaN;
    private double lastScreenY = Double.NaN;

    public LineChartView(String xLabel, String yLabel, Function<LocalDate, String> dateText,
            LineChartViewTooltipFormatter tooltip) {
        super(S);
        this.tooltip = tooltip;
        xAxis.setAccessibleText(xLabel);
        yAxis.setAccessibleText(yLabel);
        xAxis.setForceZeroInRange(false);
        yAxis.setForceZeroInRange(false);
        xAxis.setAutoRanging(false);
        xAxis.setMinorTickVisible(false);
        xAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number days) {
                return dateText.apply(LocalDate.ofEpochDay(days.longValue()));
            }

            @Override
            public Number fromString(String text) {
                return 0;
            }
        });
        yAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number value) {
                return CompactNumbers.format(value);
            }

            @Override
            public Number fromString(String text) {
                return 0;
            }
        });
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCreateSymbols(false);
        chart.setVerticalGridLinesVisible(false);
        chart.getStyleClass().addAll("uk-chart", "uk-chart-dated");
        chart.setOnMouseMoved(this::pointAt);
        // The popup never outlives the pointer: wheel, a press or the chart leaving the window also close it.
        chart.setOnScroll(_ -> closeHover());
        chart.setOnMousePressed(_ -> closeHover());
        sceneProperty().addListener((_, _, scene) -> {
            if (scene == null) {
                closeHover();
            }
        });
        chart.setOnMouseExited(_ -> {
            lastScreenX = Double.NaN;
            overlay.setVisible(false);
            hover.hide();
            emphasize(-1);
        });
        legend.setOnEntryHover(this::emphasize);
        legend.setOnEntryClick(this::toggle);
        legendSide.getStyleClass().add("uk-chart-legend-side");
        legendSide.setFitToWidth(true);
        legendSide.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        legendSide.setPrefWidth(LEGEND_SIDE_WIDTH);
        legendSide.setMinWidth(LEGEND_SIDE_WIDTH);
        empty.getStyleClass().add("uk-muted");
        empty.setMouseTransparent(true);
        guide.getStyleClass().add("uk-chart-guide");
        guide.setManaged(false);
        dot.getStyleClass().add("uk-chart-dot");
        dot.setManaged(false);
        overlay.getChildren().addAll(guide, dot);
        overlay.setMouseTransparent(true);
        overlay.setPickOnBounds(false);
        overlay.setVisible(false);
        StackPane chartBox = new StackPane(chart, empty, overlay);
        HBox.setHgrow(chartBox, Priority.ALWAYS);
        HBox plot = new HBox(S, chartBox, legendSide);
        VBox.setVgrow(plot, Priority.ALWAYS);
        getChildren().addAll(legendTop, plot);
        placeLegend(false);
        widthProperty().addListener((observable, previous, width) -> placeLegend(manySeries()));
        setAccessibleText(xLabel + ", " + yLabel);
        setAccessibleHelp(KitTexts.get(KitText.CHART_HINT));
        setFocusTraversable(true);
        addEventHandler(KeyEvent.KEY_PRESSED, this::keyPressed);
        getStyleClass().add("uk-chart-host");
        focusedProperty().addListener((_, _, focused) -> {
            if (Boolean.FALSE.equals(focused)) {
                reading = false;
                hover.hide();
                emphasize(-1);
                overlay.setVisible(false);
            }
        });
    }

    /** What the chart says when it has no lines. */
    public void setEmptyText(String text) {
        empty.setText(text);
    }

    /** Replaces the lines of the chart. */
    public void setSeries(List<LineChartViewSeries> newLines) {
        hover.hide();
        lines = List.copyOf(newLines);
        hidden.clear();
        emphasized = -1;
        List<String> names = new ArrayList<>();
        List<String[]> swatches = new ArrayList<>();
        long first = Long.MAX_VALUE;
        long last = Long.MIN_VALUE;
        for (int index = 0; index < lines.size(); index++) {
            names.add(lines.get(index).name());
            swatches.add(SeriesStyle.classes(lines.get(index).tone(), index));
            for (Point point : lines.get(index).points()) {
                first = Math.min(first, point.date().toEpochDay());
                last = Math.max(last, point.date().toEpochDay());
            }
        }
        legend.setEntries(names, swatches);
        placeLegend(manySeries());
        if (first <= last) {
            long span = Math.max(1, last - first);
            xAxis.setLowerBound(first);
            xAxis.setUpperBound(last == first ? first + 1 : last);
            xAxis.setTickUnit(Math.max(1, span / 6.0));
        } else {
            // No points: do not keep the range of the previous data.
            xAxis.setLowerBound(0);
            xAxis.setUpperBound(1);
            xAxis.setTickUnit(1);
        }
        empty.setVisible(first > last);
        // A line of a single point has no segment to draw: show the point itself.
        chart.setCreateSymbols(lines.stream().allMatch(line -> line.points().size() <= 1));
        dayCursor = -1;
        rebuild();
    }

    /**
     * Shows only the first {@code count} lines; the rest start hidden and the legend turns them on with a click. A
     * caller sorts its lines by importance and keeps a crowded chart readable.
     */
    public void showOnly(int count) {
        hidden.clear();
        for (int index = 0; index < lines.size(); index++) {
            boolean hide = index >= count;
            if (hide) {
                hidden.add(index);
            }
            legend.setHidden(index, hide);
        }
        rebuild();
    }

    private void closeHover() {
        hover.hide();
        overlay.setVisible(false);
        emphasize(-1);
    }

    /** Few lines: the legend is one row above the chart. Many lines: a scrolling column beside it. */
    private boolean manySeries() {
        return lines.size() > MANY_SERIES;
    }

    /** Beside the plot only when the plot keeps most of the width; in a narrow chart the legend goes under it. */
    private void placeLegend(boolean many) {
        boolean narrow = getWidth() > 0 && getWidth() < NARROW_WIDTH;
        boolean beside = many && !narrow;
        if (narrow == (getChildren().indexOf(legendTop) == 0)) {
            legendTop.toFront();
            if (!narrow) {
                legendTop.toBack();
            }
        }
        legend.setVertical(beside);
        legendTop.getChildren().clear();
        legendSide.setContent(null);
        if (beside) {
            legendSide.setContent(legend);
        } else {
            legendTop.getChildren().add(legend);
        }
        legendSide.setVisible(beside);
        legendSide.setManaged(beside);
        legendTop.setVisible(!beside);
        legendTop.setManaged(!beside);
    }

    public LineChart<Number, Number> chart() {
        return chart;
    }

    // ------------------------------------------------------------------------------------ data

    /** Draws the lines that are not hidden; each keeps the colour of its position among all the lines. */
    private void rebuild() {
        chart.getData().clear();
        shownIndexes.clear();
        for (int index = 0; index < lines.size(); index++) {
            if (hidden.contains(index)) {
                continue;
            }
            int lineIndex = index;
            LineChartViewSeries line = lines.get(lineIndex);
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(line.name());
            // One change for all the points: adding them one by one makes the series recount itself every time.
            List<Point> points = thinned(line.points());
            List<XYChart.Data<Number, Number>> data = new ArrayList<>(points.size());
            for (Point point : points) {
                data.add(new XYChart.Data<>(point.date().toEpochDay(), point.value()));
            }
            series.getData().setAll(data);
            String[] style = SeriesStyle.classes(line.tone(), lineIndex);
            series.nodeProperty().addListener((_, _, node) -> {
                if (node != null) {
                    StyleKeeper.keep(node, style);
                    paint(node, lineIndex);
                }
            });
            for (XYChart.Data<Number, Number> point : data) {
                point.nodeProperty().addListener((_, _, node) -> {
                    if (node != null) {
                        StyleKeeper.keep(node, style);
                    }
                });
            }
            shownIndexes.add(index);
            chart.getData().add(series);
        }
        Set<Long> distinct = new TreeSet<>();
        for (int index : shownIndexes) {
            lines.get(index).points().forEach(point -> distinct.add(point.date().toEpochDay()));
        }
        days = List.copyOf(distinct);
        dayCursor = Math.min(dayCursor, days.size() - 1);
        lineCursor = Math.max(0, Math.min(lineCursor, shownIndexes.size() - 1));
    }

    /** A line with more points than the chart can tell apart keeps evenly spaced ones, and always the last. */
    private static List<Point> thinned(List<Point> points) {
        if (points.size() <= MAX_POINTS) {
            return points;
        }
        double step = (points.size() - 1) / (double) (MAX_POINTS - 1);
        List<Point> kept = new ArrayList<>(MAX_POINTS);
        for (int index = 0; index < MAX_POINTS; index++) {
            kept.add(points.get((int) Math.round(index * step)));
        }
        return kept;
    }

    /** Hides or shows a line from the legend; the last visible line cannot be hidden. */
    private void toggle(int index) {
        if (hidden.contains(index)) {
            hidden.remove(index);
        } else if (hidden.size() < lines.size() - 1) {
            hidden.add(index);
        }
        legend.setHidden(index, hidden.contains(index));
        rebuild();
    }

    // ------------------------------------------------------------------------------ emphasis

    /** Highlights one line and fades the rest; -1 puts every line back to normal. */
    private void emphasize(int index) {
        if (index == emphasized) {
            return;
        }
        emphasized = index;
        for (int position = 0; position < chart.getData().size(); position++) {
            Node node = chart.getData().get(position).getNode();
            if (node != null) {
                paint(node, shownIndexes.get(position));
            }
        }
    }

    private void paint(Node node, int lineIndex) {
        node.getStyleClass().removeAll("uk-line-active", "uk-line-dim");
        if (emphasized >= 0 && lineIndex >= 0) {
            node.getStyleClass().add(lineIndex == emphasized ? "uk-line-active" : "uk-line-dim");
        }
    }

    /** Highlights the line nearest to the pointer and shows its value on the nearest day. */
    private void pointAt(MouseEvent event) {
        if (!QuickTooltip.isEnabled()) {
            hover.hide();
            return;
        }
        // The text only changes when the pointer reaches another day or line: do not redo the work for a pixel.
        if (Math.abs(event.getScreenX() - lastScreenX) < 2 && Math.abs(event.getScreenY() - lastScreenY) < 2) {
            return;
        }
        lastScreenX = event.getScreenX();
        lastScreenY = event.getScreenY();
        double day = xAxis.getValueForDisplay(xAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getX())
                .doubleValue();
        double value = yAxis.getValueForDisplay(yAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getY())
                .doubleValue();
        if (day < xAxis.getLowerBound() - 1 || day > xAxis.getUpperBound() + 1) {
            hover.hide();
            emphasize(-1);
            return;
        }
        present(day, value, event.getScreenX() + TOOLTIP_OFFSET, event.getScreenY() + TOOLTIP_OFFSET);
    }

    /** Highlights the line closest to the value on the nearest day and shows the tooltip at the given position. */
    private void present(double day, double value, double screenX, double screenY) {
        List<LineChartHit> hits = new ArrayList<>();
        for (int index : shownIndexes) {
            nearestPoint(lines.get(index), day).ifPresent(point -> hits.add(new LineChartHit(index, point)));
        }
        Optional<LineChartHit> closest = hits.stream()
                .min(Comparator.comparingDouble(hit -> Math.abs(hit.point().value() - value)));
        if (closest.isEmpty()) {
            hover.hide();
            return;
        }
        emphasize(closest.get().lineIndex());
        mark(closest.get());
        List<String> rows = new ArrayList<>();
        if (hits.size() <= MAX_ROWS_IN_TOOLTIP) {
            hits.forEach(hit -> rows.add(row(hit)));
        } else {
            rows.add(row(closest.get()));
        }
        String text = String.join("\n", rows);
        if (hover.isShowing() && text.equals(hover.getText())) {
            // Same content: only follow the pointer instead of laying the popup out again.
            hover.setAnchorX(screenX);
            hover.setAnchorY(screenY);
        } else {
            hover.setText(text);
            hover.show(chart, screenX, screenY);
        }
    }

    /** A dashed guide at the day and a dot on the point the tooltip talks about, in the colour of its line. */
    private void mark(LineChartHit hit) {
        Point2D top = overlay.sceneToLocal(yAxis.localToScene(0, 0));
        Point2D bottom = overlay.sceneToLocal(yAxis.localToScene(0, yAxis.getHeight()));
        Point2D at = overlay.sceneToLocal(xAxis.localToScene(
                xAxis.getDisplayPosition(hit.point().date().toEpochDay()), 0));
        Point2D atValue = overlay.sceneToLocal(yAxis.localToScene(0, yAxis.getDisplayPosition(hit.point().value())));
        if (top == null || bottom == null || at == null || atValue == null) {
            return;
        }
        guide.setStartX(at.getX());
        guide.setEndX(at.getX());
        guide.setStartY(top.getY());
        guide.setEndY(bottom.getY());
        dot.setCenterX(at.getX());
        dot.setCenterY(atValue.getY());
        dot.getStyleClass().removeIf(name -> name.startsWith("uk-series-") || name.startsWith("uk-dash-"));
        dot.getStyleClass().addAll(SeriesStyle.classes(lines.get(hit.lineIndex()).tone(), hit.lineIndex()));
        overlay.setVisible(true);
    }

    // ------------------------------------------------------------------------------ keyboard

    private void keyPressed(KeyEvent event) {
        if (days.isEmpty() || shownIndexes.isEmpty()) {
            return;
        }
        if (!reading && event.getCode().isArrowKey()) {
            // The first arrow key only starts reading, at the latest day: nothing is emphasized before it.
            reading = true;
            if (dayCursor < 0) {
                dayCursor = days.size() - 1;
            }
            reach();
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case LEFT -> dayCursor = Math.max(0, dayCursor - 1);
            case RIGHT -> dayCursor = Math.min(days.size() - 1, dayCursor + 1);
            case HOME -> dayCursor = 0;
            case END -> dayCursor = days.size() - 1;
            case UP -> lineCursor = Math.floorMod(lineCursor - 1, shownIndexes.size());
            case DOWN -> lineCursor = Math.floorMod(lineCursor + 1, shownIndexes.size());
            case ESCAPE -> {
                hover.hide();
                overlay.setVisible(false);
                return;
            }
            default -> {
                return;
            }
        }
        reach();
        event.consume();
    }

    /** Moves the keyboard position to the chosen line on the chosen day: highlights it, reads it out, shows it. */
    private void reach() {
        if (days.isEmpty() || shownIndexes.isEmpty() || dayCursor < 0) {
            return;
        }
        double day = days.get(dayCursor);
        LineChartViewSeries line = lines.get(shownIndexes.get(Math.min(lineCursor, shownIndexes.size() - 1)));
        Optional<Point> point = nearestPoint(line, day);
        if (point.isEmpty()) {
            return;
        }
        double value = point.get().value();
        Point2D atDay = xAxis.localToScreen(xAxis.getDisplayPosition(day), 0);
        Point2D atValue = yAxis.localToScreen(0, yAxis.getDisplayPosition(value));
        if (atDay == null || atValue == null) {
            return;
        }
        double screenX = atDay.getX() + TOOLTIP_OFFSET;
        double screenY = atValue.getY() + TOOLTIP_OFFSET;
        setAccessibleText(tooltip.format(line.name(), point.get().date(), value));
        if (QuickTooltip.isEnabled()) {
            present(day, value, screenX, screenY);
        }
    }

    private Optional<Point> nearestPoint(LineChartViewSeries line, double day) {
        return line.points().stream()
                .min(Comparator.comparingDouble(point -> Math.abs(point.date().toEpochDay() - day)));
    }

    private String row(LineChartHit hit) {
        return tooltip.format(lines.get(hit.lineIndex()).name(), hit.point().date(), hit.point().value());
    }
}
