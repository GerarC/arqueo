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
import javafx.scene.Node;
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
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.LEGEND_SIDE_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.LineChartViewConstants.MANY_SERIES;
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
        chart.setOnMouseExited(event -> {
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
        HBox.setHgrow(chart, Priority.ALWAYS);
        HBox plot = new HBox(S, chart, legendSide);
        VBox.setVgrow(plot, Priority.ALWAYS);
        getChildren().addAll(legendTop, plot);
        placeLegend(false);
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
            swatches.add(SeriesStyle.classes(null, index));
            for (Point point : lines.get(index).points()) {
                first = Math.min(first, point.date().toEpochDay());
                last = Math.max(last, point.date().toEpochDay());
            }
        }
        legend.setEntries(names, swatches);
        placeLegend(lines.size() > MANY_SERIES);
        if (first <= last) {
            long span = Math.max(1, last - first);
            xAxis.setLowerBound(first);
            xAxis.setUpperBound(last == first ? first + 1 : last);
            xAxis.setTickUnit(Math.max(1, span / 6.0));
        }
        rebuild();
    }

    /** Few lines: the legend is one row above the chart. Many lines: a scrolling column beside it. */
    private void placeLegend(boolean beside) {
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
            String[] style = SeriesStyle.classes(null, lineIndex);
            series.nodeProperty().addListener((observable, previous, node) -> {
                if (node != null) {
                    StyleKeeper.keep(node, style);
                    paint(node, lineIndex);
                }
            });
            shownIndexes.add(index);
            chart.getData().add(series);
        }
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
        double day = xAxis.getValueForDisplay(xAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getX())
                .doubleValue();
        double value = yAxis.getValueForDisplay(yAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getY())
                .doubleValue();
        if (day < xAxis.getLowerBound() - 1 || day > xAxis.getUpperBound() + 1) {
            hover.hide();
            emphasize(-1);
            return;
        }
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
        List<String> rows = new ArrayList<>();
        if (hits.size() <= MAX_ROWS_IN_TOOLTIP) {
            hits.forEach(hit -> rows.add(row(hit)));
        } else {
            rows.add(row(closest.get()));
        }
        hover.setText(String.join("\n", rows));
        hover.show(chart, event.getScreenX() + TOOLTIP_OFFSET, event.getScreenY() + TOOLTIP_OFFSET);
    }

    private Optional<Point> nearestPoint(LineChartViewSeries line, double day) {
        return line.points().stream()
                .min(Comparator.comparingDouble(point -> Math.abs(point.date().toEpochDay() - day)));
    }

    private String row(LineChartHit hit) {
        return tooltip.format(lines.get(hit.lineIndex()).name(), hit.point().date(), hit.point().value());
    }
}
