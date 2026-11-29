package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

/**
 * A line chart over dates: the x axis is a number axis in epoch days shown as dates. Axis labels, the date text
 * and the tooltip text are supplied by the caller. Moving the mouse over the chart shows, next to the pointer, the
 * values of every line on the day nearest to it, so dense lines can be read without aiming at a point.
 */
public final class LineChartView extends StackPane {

    private static final double TOOLTIP_OFFSET = 14;

    /** One point of a series. */
    public record Point(LocalDate date, double value) {
    }

    /** A named line. */
    public record Series(String name, List<Point> points) {

        public Series {
            points = List.copyOf(points);
        }
    }

    /** Builds the tooltip text of a point. */
    @FunctionalInterface
    public interface TooltipFormatter {
        String format(String seriesName, LocalDate date, double value);
    }

    private final NumberAxis xAxis = new NumberAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
    private final TooltipFormatter tooltip;
    private final Tooltip hover = new Tooltip();
    private List<Series> lines = List.of();

    public LineChartView(String xLabel, String yLabel, Function<LocalDate, String> dateText,
            TooltipFormatter tooltip) {
        this.tooltip = tooltip;
        xAxis.setLabel(xLabel);
        yAxis.setLabel(yLabel);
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
        chart.setAnimated(false);
        chart.setOnMouseMoved(this::showValues);
        chart.setOnMouseExited(event -> hover.hide());
        getChildren().add(chart);
    }

    /** Replaces the lines of the chart. */
    public void setSeries(List<Series> newLines) {
        hover.hide();
        lines = List.copyOf(newLines);
        chart.getData().clear();
        long first = Long.MAX_VALUE;
        long last = Long.MIN_VALUE;
        for (Series line : lines) {
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(line.name());
            for (Point point : line.points()) {
                long day = point.date().toEpochDay();
                first = Math.min(first, day);
                last = Math.max(last, day);
                series.getData().add(new XYChart.Data<>(day, point.value()));
            }
            chart.getData().add(series);
        }
        if (first <= last) {
            long span = Math.max(1, last - first);
            xAxis.setLowerBound(first);
            xAxis.setUpperBound(last == first ? first + 1 : last);
            xAxis.setTickUnit(Math.max(1, span / 6.0));
        }
    }

    public LineChart<Number, Number> chart() {
        return chart;
    }

    /** Shows the value of every line on the day nearest to the mouse. */
    private void showValues(MouseEvent event) {
        if (!QuickTooltip.isEnabled()) {
            hover.hide();
            return;
        }
        double x = xAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getX();
        double day = xAxis.getValueForDisplay(x).doubleValue();
        if (day < xAxis.getLowerBound() - 1 || day > xAxis.getUpperBound() + 1) {
            hover.hide();
            return;
        }
        List<String> rows = new ArrayList<>();
        for (Series line : lines) {
            line.points().stream().min(Comparator.comparingDouble(point -> Math.abs(point.date().toEpochDay() - day)))
                    .ifPresent(point -> rows.add(tooltip.format(line.name(), point.date(), point.value())));
        }
        if (rows.isEmpty()) {
            hover.hide();
            return;
        }
        hover.setText(String.join("\n", rows));
        hover.show(chart, event.getScreenX() + TOOLTIP_OFFSET, event.getScreenY() + TOOLTIP_OFFSET);
    }
}
