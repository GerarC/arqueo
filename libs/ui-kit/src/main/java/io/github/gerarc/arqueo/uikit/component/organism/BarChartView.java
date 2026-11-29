package io.github.gerarc.arqueo.uikit.component.organism;

import java.util.List;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.layout.StackPane;

/**
 * A grouped vertical bar chart: one group per category, one bar per series in it. Negative values are drawn below
 * the zero line. Series colours come from the theme; axis titles and tooltip text are supplied by the caller.
 */
public final class BarChartView extends StackPane {

    /** One bar of a series: its category (the group it belongs to) and its value. */
    public record Bar(String category, double value) {
    }

    /** A named series (one bar in every group). */
    public record Series(String name, List<Bar> bars) {

        public Series {
            bars = List.copyOf(bars);
        }
    }

    /** Builds the tooltip text of a bar. */
    @FunctionalInterface
    public interface TooltipFormatter {
        String format(String seriesName, String category, double value);
    }

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
    private final TooltipFormatter tooltip;
    private BarClickHandler onBarClicked;

    /** What happens when a bar is clicked. */
    @FunctionalInterface
    public interface BarClickHandler {
        void clicked(String seriesName, String category);
    }

    /** Makes the bars clickable (the pointer turns into a hand over them); null makes them inert again. */
    public void setOnBarClicked(BarClickHandler handler) {
        this.onBarClicked = handler;
    }

    public BarChartView(String xLabel, String yLabel, TooltipFormatter tooltip) {
        this.tooltip = tooltip;
        xAxis.setLabel(xLabel);
        yAxis.setLabel(yLabel);
        yAxis.setForceZeroInRange(true);
        chart.setAnimated(false);
        chart.setLegendVisible(true);
        getChildren().add(chart);
    }

    /** Replaces the series of the chart. */
    public void setSeries(List<Series> groups) {
        chart.getData().clear();
        for (Series group : groups) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(group.name());
            for (Bar bar : group.bars()) {
                XYChart.Data<String, Number> data = new XYChart.Data<>(bar.category(), bar.value());
                data.nodeProperty().addListener((observable, previous, node) -> {
                    if (node != null) {
                        QuickTooltip.install(node, tooltip.format(group.name(), bar.category(), bar.value()));
                        node.setOnMouseClicked(event -> {
                            if (onBarClicked != null) {
                                onBarClicked.clicked(group.name(), bar.category());
                            }
                        });
                        node.setOnMouseEntered(event -> {
                            if (onBarClicked != null) {
                                node.setCursor(javafx.scene.Cursor.HAND);
                            }
                        });
                    }
                });
                series.getData().add(data);
            }
            chart.getData().add(series);
        }
    }

    public BarChart<String, Number> chart() {
        return chart;
    }
}
