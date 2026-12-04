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
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CompactNumbers;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import io.github.gerarc.arqueo.uikit.component.organism.utils.StyleKeeper;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ChartConstants.BAR_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ChartConstants.CATEGORY_GAP;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A grouped vertical bar chart: one group per category, one bar per series in it. Negative values are drawn below
 * the zero line. A legend above the chart names the series; the axis titles are not drawn (the panel that holds the
 * chart says what it measures) but are kept as the accessible names of the axes, and the value axis uses short
 * labels. Series colours come from the stylesheet; the tooltip text is supplied by the caller.
 */
public final class BarChartView extends VBox {

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
    private final ChartLegend legend = new ChartLegend();
    private final BarChartViewTooltipFormatter tooltip;
    private BarClickHandler onBarClicked;

    /** Makes the bars clickable (the pointer turns into a hand over them); null makes them inert again. */
    public void setOnBarClicked(BarClickHandler handler) {
        this.onBarClicked = handler;
    }

    public BarChartView(String xLabel, String yLabel, BarChartViewTooltipFormatter tooltip) {
        this.tooltip = tooltip;
        super(S);
        xAxis.setAccessibleText(xLabel);
        yAxis.setAccessibleText(yLabel);
        yAxis.setForceZeroInRange(true);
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
        chart.setCategoryGap(CATEGORY_GAP);
        chart.setBarGap(BAR_GAP);
        chart.setVerticalGridLinesVisible(false);
        chart.getStyleClass().add("uk-chart");
        VBox.setVgrow(chart, javafx.scene.layout.Priority.ALWAYS);
        getChildren().addAll(legend, chart);
    }

    /** Replaces the series of the chart. */
    public void setSeries(List<BarChartViewSeries> groups) {
        chart.getData().clear();
        List<String> names = new ArrayList<>();
        List<String[]> swatches = new ArrayList<>();
        for (int index = 0; index < groups.size(); index++) {
            BarChartViewSeries group = groups.get(index);
            String[] style = SeriesStyle.classes(group.tone(), index);
            names.add(group.name());
            swatches.add(style);
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(group.name());
            for (Bar bar : group.bars()) {
                XYChart.Data<String, Number> data = new XYChart.Data<>(bar.category(), bar.value());
                data.nodeProperty().addListener((_, _, node) -> {
                    if (node != null) {
                        StyleKeeper.keep(node, style);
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
        legend.setEntries(names, swatches);
    }

    public BarChart<String, Number> chart() {
        return chart;
    }
}
