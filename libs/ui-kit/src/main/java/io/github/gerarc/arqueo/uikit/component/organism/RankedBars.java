package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.Cursor;
import java.util.function.IntConsumer;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewTooltipFormatter;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.DoubleFunction;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.BAR_THICKNESS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.CELLS_PER_ROW;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.NAME_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.NARROW_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.ROW_GAP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.RankedBarsConstants.VALUE_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Horizontal bars, one per item, in the order given (biggest first, usually): the name on the left where it can be read
 * whole, a bar as long as its share of the biggest value and the value on the right. It replaces a vertical bar chart
 * whose category names are long. Every row has a tooltip, is a stop of the keyboard and shows its focus ring.
 */
public final class RankedBars extends VBox {

    private final DoubleFunction<String> valueText;
    private final BarChartViewTooltipFormatter tooltip;
    private final Label empty = new Label(KitTexts.get(KitText.NO_DATA));
    private final GridPane grid = new GridPane();
    private String series = "";
    private IntConsumer chosen;

    /**
     * @param valueText what to print at the end of a row for a value
     * @param tooltip   the tooltip of a row, with the series name, the item name and the value
     */
    public RankedBars(DoubleFunction<String> valueText, BarChartViewTooltipFormatter tooltip) {
        super(S);
        this.valueText = valueText;
        this.tooltip = tooltip;
        empty.getStyleClass().add("uk-muted");
        grid.setVgap(ROW_GAP);
        grid.setHgap(S);
        grid.getColumnConstraints().addAll(fixed(NAME_WIDTH), grow(), fixed(VALUE_WIDTH));
        getChildren().addAll(empty, grid);
        setMinWidth(0);
        widthProperty().addListener((observable, previous, width) -> arrange());
    }

    /** Three columns where they fit; in a narrow chart the bar takes its own line under the name and the value. */
    private void arrange() {
        boolean narrow = getWidth() > 0 && getWidth() < NARROW_WIDTH;
        grid.getColumnConstraints().setAll(narrow ? grow() : fixed(NAME_WIDTH), grow(),
                narrow ? new ColumnConstraints() : fixed(VALUE_WIDTH));
        List<Node> cells = grid.getChildren();
        for (int i = 0; i < cells.size(); i++) {
            int row = i / CELLS_PER_ROW;
            int cell = i % CELLS_PER_ROW;
            boolean bar = cell == 1;
            GridPane.setConstraints(cells.get(i), narrow && bar ? 0 : cell, narrow ? 2 * row + (bar ? 1 : 0) : row,
                    narrow ? (bar ? CELLS_PER_ROW : cell == 0 ? 2 : 1) : 1, 1);
        }
    }

    /** What the chart says when it has no rows. */
    public void setEmptyText(String text) {
        empty.setText(text);
    }

    /** Replaces the rows; {@code seriesName} is what the tooltips call the measure ("Spent"). */
    /** Makes the rows clickable (and usable with Enter); told the position of the row. Set before the bars. */
    public void setOnChosen(IntConsumer action) {
        chosen = action;
    }

    public void setBars(String seriesName, List<Bar> bars) {
        series = seriesName;
        grid.getChildren().clear();
        empty.setVisible(bars.isEmpty());
        empty.setManaged(bars.isEmpty());
        double max = bars.stream().mapToDouble(bar -> Math.abs(bar.value())).max().orElse(0);
        for (int index = 0; index < bars.size(); index++) {
            row(index, bars.get(index), max);
        }
        arrange();
    }

    private void row(int index, Bar bar, double max) {
        Label name = new Label(bar.category());
        name.getStyleClass().add("uk-text-label");
        name.setTextOverrun(OverrunStyle.ELLIPSIS);
        name.setMaxWidth(Double.MAX_VALUE);
        StackPane track = new StackPane();
        track.getStyleClass().add("uk-ranked-track");
        track.setAlignment(Pos.CENTER_LEFT);
        track.setMinHeight(BAR_THICKNESS);
        track.setPrefHeight(BAR_THICKNESS);
        Region fill = new Region();
        fill.getStyleClass().add("uk-ranked-bar");
        double share = max <= 0 ? 0 : Math.abs(bar.value()) / max;
        fill.maxWidthProperty().bind(track.widthProperty().multiply(share));
        fill.prefWidthProperty().bind(track.widthProperty().multiply(share));
        track.getChildren().add(fill);
        Label value = new Label(valueText.apply(bar.value()));
        value.getStyleClass().add("uk-text-label");
        value.setMaxWidth(Double.MAX_VALUE);
        value.setAlignment(Pos.CENTER_RIGHT);
        String text = tooltip.format(series, bar.category(), bar.value());
        for (Label label : List.of(name, value)) {
            label.setMinWidth(0);
        }
        grid.add(name, 0, index);
        grid.add(track, 1, index);
        grid.add(value, 2, index);
        GridPane.setHgrow(track, Priority.ALWAYS);
        for (javafx.scene.Node node : List.of(name, track, value)) {
            QuickTooltip.install(node, text);
            node.setFocusTraversable(false);
        }
        track.setFocusTraversable(true);
        track.setAccessibleText(text);
        if (chosen != null) {
            IntConsumer action = chosen;
            for (javafx.scene.Node node : List.of(name, track, value)) {
                node.setCursor(Cursor.HAND);
                node.setOnMouseClicked(event -> action.accept(index));
            }
            track.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                    action.accept(index);
                    event.consume();
                }
            });
        }
    }

    private static ColumnConstraints fixed(double width) {
        ColumnConstraints column = new ColumnConstraints(width, width, width);
        column.setHgrow(Priority.NEVER);
        return column;
    }

    private static ColumnConstraints grow() {
        ColumnConstraints column = new ColumnConstraints();
        column.setHgrow(Priority.ALWAYS);
        return column;
    }
}
