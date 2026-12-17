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
import javafx.application.Platform;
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
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.shape.Polygon;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ChartConstants.BAR_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ChartConstants.CATEGORY_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ChartConstants.MARKER_SIZE;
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
    private int itReached = -1;
    /** Whether the keyboard has started reading the chart since it got the focus. */
    private boolean reading;
    private BarClickHandler onBarClicked;
    private final Pane markerLayer = new Pane();
    private BarChartViewSeries markerSeries;
    private boolean highlightPeak;
    private boolean markersQueued;
    private List<BarChartViewSeries> barSeries = List.of();

    /** Makes the bars clickable (the pointer turns into a hand over them); null makes them inert again. */
    public void setOnBarClicked(BarClickHandler handler) {
        this.onBarClicked = handler;
        clickable.set(handler != null);
    }

    /** With a single series, draws its highest bar in full colour and the others softer. Call it before {@link #setSeries}. */
    public void setHighlightPeak(boolean value) {
        highlightPeak = value;
        chart.getStyleClass().remove("uk-chart-peaks");
        if (value) {
            chart.getStyleClass().add("uk-chart-peaks");
        }
    }

    /**
     * Draws one more series as a marker over each category instead of a bar (the net of a month over its income and
     * expense bars). It has its own legend entry and tooltip; pass null to remove it.
     */
    public void setMarkerSeries(BarChartViewSeries series) {
        markerSeries = series;
        refreshLegend();
        queueMarkers();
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
        markerLayer.setPickOnBounds(false);
        xAxis.setTickLabelRotation(0);
        Runnable relayout = this::queueMarkers;
        yAxis.heightProperty().addListener((_, _, _) -> relayout.run());
        xAxis.widthProperty().addListener((_, _, _) -> relayout.run());
        yAxis.lowerBoundProperty().addListener((_, _, _) -> relayout.run());
        yAxis.upperBoundProperty().addListener((_, _, _) -> relayout.run());
        StackPane plot = new StackPane(chart, markerLayer, empty);
        VBox.setVgrow(plot, Priority.ALWAYS);
        getChildren().addAll(legend, plot);
        setFocusTraversable(true);
        addEventHandler(KeyEvent.KEY_PRESSED, this::keyPressed);
        getStyleClass().add("uk-chart-host");
        focusedProperty().addListener((observable, previous, focused) -> {
            if (Boolean.FALSE.equals(focused)) {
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
        itReached = -1;
        barSeries = List.copyOf(groups);
        boolean anyBar = false;
        double peak = groups.size() == 1
                ? groups.getFirst().bars().stream().mapToDouble(Bar::value).max().orElse(Double.NaN) : Double.NaN;
        for (int index = 0; index < groups.size(); index++) {
            BarChartViewSeries group = groups.get(index);
            String[] style = SeriesStyle.classes(group.tone(), index);
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(group.name());
            for (Bar bar : group.bars()) {
                anyBar = true;
                XYChart.Data<String, Number> data = new XYChart.Data<>(bar.category(), bar.value());
                readings.add(new Reading(group.name(), bar.category(), bar.value(), data));
                data.nodeProperty().addListener((_, _, node) -> {
                    if (node != null) {
                        boolean isPeak = highlightPeak && bar.value() == peak;
                        StyleKeeper.keep(node, isPeak ? java.util.stream.Stream.concat(java.util.Arrays.stream(style),
                                java.util.stream.Stream.of("uk-bar-peak")).toArray(String[]::new) : style);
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
        readings.sort(java.util.Comparator.comparingInt(read -> categories.indexOf(read.category())));
        empty.setVisible(!anyBar);
        refreshLegend();
        queueMarkers();
    }

    /** The legend names the bar series and the marker series; one lone series needs no legend. */
    private void refreshLegend() {
        List<String> names = new ArrayList<>();
        List<String[]> swatches = new ArrayList<>();
        for (int index = 0; index < barSeries.size(); index++) {
            names.add(barSeries.get(index).name());
            swatches.add(SeriesStyle.classes(barSeries.get(index).tone(), index));
        }
        if (markerSeries != null) {
            names.add(markerSeries.name());
            swatches.add(new String[] {"uk-series-marker"});
        }
        legend.setEntries(names, swatches);
        boolean show = names.size() > 1;
        legend.setVisible(show);
        legend.setManaged(show);
    }

    /** Places the markers once the chart has been laid out; many changes in a pulse place them once. */
    private void queueMarkers() {
        if (markersQueued) {
            return;
        }
        markersQueued = true;
        Platform.runLater(() -> {
            markersQueued = false;
            placeMarkers();
        });
    }

    private void placeMarkers() {
        markerLayer.getChildren().clear();
        if (markerSeries == null) {
            return;
        }
        double top = yAxis.getDisplayPosition(yAxis.getUpperBound());
        double bottom = yAxis.getDisplayPosition(yAxis.getLowerBound());
        for (Bar bar : markerSeries.bars()) {
            double x = xAxis.getDisplayPosition(bar.category());
            double y = Math.max(Math.min(top, bottom), Math.min(Math.max(top, bottom),
                    yAxis.getDisplayPosition(bar.value())));
            Point2D at = markerLayer.sceneToLocal(xAxis.localToScene(x, 0));
            Point2D level = markerLayer.sceneToLocal(yAxis.localToScene(0, y));
            if (Double.isNaN(x) || at == null || level == null) {
                continue;
            }
            double half = MARKER_SIZE / 2;
            Polygon diamond = new Polygon(at.getX(), level.getY() - half, at.getX() + half, level.getY(),
                    at.getX(), level.getY() + half, at.getX() - half, level.getY());
            diamond.getStyleClass().add("uk-bar-marker");
            QuickTooltip.install(diamond, tooltip.format(markerSeries.name(), bar.category(), bar.value()));
            markerLayer.getChildren().add(diamond);
        }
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
            reach(Math.max(itReached, 0));
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case LEFT, UP -> reach(Math.max(0, itReached - 1));
            case RIGHT, DOWN -> reach(Math.min(readings.size() - 1, itReached + 1));
            case HOME -> reach(0);
            case END -> reach(readings.size() - 1);
            case ENTER, SPACE -> {
                if (itReached >= 0) {
                    click(readings.get(itReached).series(), readings.get(itReached).category());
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
        itReached = index;
        Reading read = readings.get(index);
        String text = tooltip.format(read.series(), read.category(), read.value());
        setAccessibleText(text);
        Node node = read.data().getNode();
        if (node != null) {
            node.pseudoClassStateChanged(REACHED, true);
            focusTip.show(node, text);
        }
    }

    private void unmark() {
        if (itReached >= 0 && itReached < readings.size()) {
            Node node = readings.get(itReached).data().getNode();
            if (node != null) {
                node.pseudoClassStateChanged(REACHED, false);
            }
        }
    }
}
