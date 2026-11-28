package io.github.gerarc.arqueo.uikit.component.organism;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

/**
 * A line chart over dates: the x axis is a number axis in epoch days shown as dates. Axis labels, the date text
 * and the tooltip text are supplied by the caller.
 */
public final class LineChartView extends StackPane {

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
        getChildren().add(chart);
    }

    /** Replaces the lines of the chart. */
    public void setSeries(List<Series> lines) {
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
                XYChart.Data<Number, Number> data = new XYChart.Data<>(day, point.value());
                data.nodeProperty().addListener((observable, previous, node) -> {
                    if (node != null) {
                        Tooltip.install(node, new Tooltip(tooltip.format(line.name(), point.date(), point.value())));
                    }
                });
                series.getData().add(data);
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
}
