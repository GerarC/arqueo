package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewTooltipFormatter;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarClickHandler;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CompactNumbers;
import io.github.gerarc.arqueo.uikit.component.organism.utils.FocusTooltip;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import io.github.gerarc.arqueo.uikit.component.organism.utils.StyleKeeper;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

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
 *
 * <p>With no bars it says so ({@link #setEmptyText}). From the keyboard the chart is one stop: the arrow keys move from
 * bar to bar (the bar reached is read out and its tooltip opens), Home and End go to the first and last bar, and Enter
 * clicks the bar when bars are clickable.
 */
public final class BarChartView extends VBox {

    private static final PseudoClass REACHED = PseudoClass.getPseudoClass("uk-reached");

    /** A bar as the keyboard sees it, in reading order: by category, then by series. */
    private record Reading(String series, String category, double value, XYChart.Data<String, Number> data) {
    }

    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
    private final ChartLegend legend = new ChartLegend();
    private final Label empty = new Label(KitTexts.get(KitText.NO_DATA));
    private final BarChartViewTooltipFormatter tooltip;
    private final BooleanProperty clickable = new SimpleBooleanProperty(this, "clickable");
    private final FocusTooltip focusTip = new FocusTooltip();
    private final List<Reading> readings = new ArrayList<>();
    private int reached = -1;
    /** Whether the keyboard has started reading the chart since it got the focus. */
    private boolean reading;
    private BarClickHandler onBarClicked;

    /** Makes the bars clickable (the pointer turns into a hand over them); null makes them inert again. */
    public void setOnBarClicked(BarClickHandler handler) {
        this.onBarClicked = handler;
        clickable.set(handler != null);
    }

    /** What the chart says when it has no bars. */
    public void setEmptyText(String text) {
        empty.setText(text);
    }

    public BarChartView(String xLabel, String yLabel, BarChartViewTooltipFormatter tooltip) {
        this.tooltip = tooltip;
        super(S);
        xAxis.setAccessibleText(xLabel);
        yAxis.setAccessibleText(yLabel);
        setAccessibleText(xLabel + ", " + yLabel);
        setAccessibleHelp(KitTexts.get(KitText.CHART_HINT));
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
        empty.getStyleClass().add("uk-muted");
        empty.setVisible(true);
        empty.setMouseTransparent(true);
        StackPane plot = new StackPane(chart, empty);
        VBox.setVgrow(plot, Priority.ALWAYS);
        getChildren().addAll(legend, plot);
        setFocusTraversable(true);
        addEventHandler(KeyEvent.KEY_PRESSED, this::keyPressed);
        getStyleClass().add("uk-chart-host");
        focusedProperty().addListener((observable, previous, focused) -> {
            if (!focused) {
                reading = false;
                focusTip.hide();
                unmark();
            }
        });
    }

    /** Replaces the series of the chart. */
    public void setSeries(List<BarChartViewSeries> groups) {
        focusTip.hide();
        chart.getData().clear();
        readings.clear();
        reached = -1;
        List<String> names = new ArrayList<>();
        List<String[]> swatches = new ArrayList<>();
        boolean anyBar = false;
        for (int index = 0; index < groups.size(); index++) {
            BarChartViewSeries group = groups.get(index);
            String[] style = SeriesStyle.classes(group.tone(), index);
            names.add(group.name());
            swatches.add(style);
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(group.name());
            for (Bar bar : group.bars()) {
                anyBar = true;
                XYChart.Data<String, Number> data = new XYChart.Data<>(bar.category(), bar.value());
                readings.add(new Reading(group.name(), bar.category(), bar.value(), data));
                data.nodeProperty().addListener((_, _, node) -> {
                    if (node != null) {
                        StyleKeeper.keep(node, style);
                        String text = tooltip.format(group.name(), bar.category(), bar.value());
                        QuickTooltip.install(node, text);
                        node.setOnMouseClicked(_ -> click(group.name(), bar.category()));
                        // The hand follows the setting, whenever it is made: it is not decided when the bar appears.
                        node.cursorProperty().bind(Bindings.when(clickable).then(Cursor.HAND).otherwise((Cursor) null));
                    }
                });
                series.getData().add(data);
            }
            chart.getData().add(series);
        }
        // Reading order: by category (in the order they first appear), then by series.
        List<String> categories = readings.stream().map(Reading::category).distinct().toList();
        readings.sort(java.util.Comparator.comparingInt(reading -> categories.indexOf(reading.category())));
        empty.setVisible(!anyBar);
        legend.setEntries(names, swatches);
    }

    public BarChart<String, Number> chart() {
        return chart;
    }

    private void click(String series, String category) {
        if (onBarClicked != null) {
            onBarClicked.clicked(series, category);
        }
    }

    private void keyPressed(KeyEvent event) {
        if (readings.isEmpty()) {
            return;
        }
        if (!reading && event.getCode().isArrowKey()) {
            // The first arrow key only starts reading, at the bar the chart was left on: nothing moves.
            reading = true;
            reach(Math.max(reached, 0));
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case LEFT, UP -> reach(Math.max(0, reached - 1));
            case RIGHT, DOWN -> reach(Math.min(readings.size() - 1, reached + 1));
            case HOME -> reach(0);
            case END -> reach(readings.size() - 1);
            case ENTER, SPACE -> {
                if (reached >= 0) {
                    click(readings.get(reached).series(), readings.get(reached).category());
                }
            }
            case ESCAPE -> {
                focusTip.hide();
                return;
            }
            default -> {
                return;
            }
        }
        event.consume();
    }

    /** Moves the keyboard position to a bar: marks it, reads it out and opens its tooltip. */
    private void reach(int index) {
        if (readings.isEmpty()) {
            return;
        }
        unmark();
        reached = index;
        Reading reading = readings.get(index);
        String text = tooltip.format(reading.series(), reading.category(), reading.value());
        setAccessibleText(text);
        Node node = reading.data().getNode();
        if (node != null) {
            node.pseudoClassStateChanged(REACHED, true);
            focusTip.show(node, text);
        }
    }

    private void unmark() {
        if (reached >= 0 && reached < readings.size()) {
            Node node = readings.get(reached).data().getNode();
            if (node != null) {
                node.pseudoClassStateChanged(REACHED, false);
            }
        }
    }
}
