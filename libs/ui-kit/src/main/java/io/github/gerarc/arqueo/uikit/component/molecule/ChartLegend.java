package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.NAME_MAX_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.SWATCH_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.VERTICAL_WRAP;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * The legend of a chart: a small square in the colour of each series followed by its name. The squares take their
 * colour from the given style classes, the same ones the chart gives the series, so both always agree. It is also a
 * control for charts with many series: pointing at an entry reports its index (so the chart can highlight that
 * series; -1 when the pointer leaves) and clicking an entry reports it too (so the chart can hide or show it).
 */
public final class ChartLegend extends FlowPane {

    private static final PseudoClass OFF = PseudoClass.getPseudoClass("off");

    private final List<HBox> entries = new ArrayList<>();
    private IntConsumer onHover = index -> { };
    private IntConsumer onClick = index -> { };

    public ChartLegend() {
        super(L, XS);
        getStyleClass().add("uk-chart-legend");
    }

    /** Lays the entries out in one column (for the side of a chart) or in a wrapping row (above it). */
    public void setVertical(boolean vertical) {
        setOrientation(vertical ? Orientation.VERTICAL : Orientation.HORIZONTAL);
        setPrefWrapLength(vertical ? VERTICAL_WRAP : USE_COMPUTED_SIZE);
    }

    public void setOnEntryHover(IntConsumer handler) {
        this.onHover = handler;
    }

    public void setOnEntryClick(IntConsumer handler) {
        this.onClick = handler;
    }

    /** Replaces the entries; both lists have one element per series, in the same order. */
    public void setEntries(List<String> names, List<String[]> swatchStyleClasses) {
        getChildren().clear();
        entries.clear();
        for (int i = 0; i < names.size(); i++) {
            int index = i;
            Region swatch = new Region();
            swatch.getStyleClass().addAll("uk-swatch");
            swatch.getStyleClass().addAll(swatchStyleClasses.get(i));
            swatch.setMinSize(SWATCH_SIZE, SWATCH_SIZE);
            swatch.setPrefSize(SWATCH_SIZE, SWATCH_SIZE);
            swatch.setMaxSize(SWATCH_SIZE, SWATCH_SIZE);
            Label name = new Label(names.get(i));
            name.getStyleClass().addAll("uk-muted", "uk-text-label");
            name.setMaxWidth(NAME_MAX_WIDTH);
            // Account names share their start and differ at the end, so the middle is what gets cut.
            name.setTextOverrun(OverrunStyle.CENTER_ELLIPSIS);
            Tooltip.install(name, new Tooltip(names.get(i)));
            HBox entry = new HBox(S, swatch, name);
            entry.getStyleClass().add("uk-legend-entry");
            entry.setCursor(Cursor.HAND);
            entry.setOnMouseEntered(event -> onHover.accept(index));
            entry.setOnMouseExited(event -> onHover.accept(-1));
            entry.setOnMouseClicked(event -> onClick.accept(index));
            entries.add(entry);
            getChildren().add(entry);
        }
        setManaged(!names.isEmpty());
        setVisible(!names.isEmpty());
    }

    /** Marks an entry as hidden in the chart (shown crossed out and faded). */
    public void setHidden(int index, boolean hidden) {
        entries.get(index).pseudoClassStateChanged(OFF, hidden);
    }
}
