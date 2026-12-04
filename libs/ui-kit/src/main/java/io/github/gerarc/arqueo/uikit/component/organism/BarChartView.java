package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewTooltipFormatter;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarClickHandler;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.StackPane;

import java.util.List;

/**
 * A grouped vertical bar chart: one group per category, one bar per series in it. Negative values are drawn below
 * the zero line. BarChartViewSeries colours come from the theme; axis titles and tooltip text are supplied by the caller.
 */
public final class BarChartView extends StackPane {

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
    private final BarChartViewTooltipFormatter tooltip;
    private BarClickHandler onBarClicked;

    /** Makes the bars clickable (the pointer turns into a hand over them); null makes them inert again. */
    public void setOnBarClicked(BarClickHandler handler) {
        this.onBarClicked = handler;
    }

    public BarChartView(String xLabel, String yLabel, BarChartViewTooltipFormatter tooltip) {
        this.tooltip = tooltip;
        xAxis.setLabel(xLabel);
        yAxis.setLabel(yLabel);
        yAxis.setForceZeroInRange(true);
        chart.setAnimated(false);
        chart.setLegendVisible(true);
        getChildren().add(chart);
    }

    /** Replaces the series of the chart. */
    public void setSeries(List<BarChartViewSeries> groups) {
        chart.getData().clear();
        for (BarChartViewSeries group : groups) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(group.name());
            for (Bar bar : group.bars()) {
                XYChart.Data<String, Number> data = new XYChart.Data<>(bar.category(), bar.value());
                data.nodeProperty().addListener((_, _, node) -> {
                    if (node != null) {
                        QuickTooltip.install(node, tooltip.format(group.name(), bar.category(), bar.value()));
                        node.setOnMouseClicked(_ -> {
                            if (onBarClicked != null) {
                                onBarClicked.clicked(group.name(), bar.category());
                            }
                        });
                        node.setOnMouseEntered(_ -> {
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
