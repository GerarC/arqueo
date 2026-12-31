package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * A fixed panel (a form) beside a growing one (its list), or above it when the width has no room for both side by
 * side.
 */
public final class SplitPanels extends GridPane {

    private final Node side;
    private final Node main;
    private final double stackBelow;
    private boolean stacked;

    public SplitPanels(double gap, double stackBelow, Node side, Node main) {
        this.side = side;
        this.main = main;
        this.stackBelow = stackBelow;
        setHgap(gap);
        setVgap(gap);
        // The grid asks for no width of its own, so it can be told how narrow it is.
        setMinWidth(0);
        setMinHeight(Region.USE_PREF_SIZE);
        getChildren().addAll(side, main);
        place();
        widthProperty().addListener((observable, previous, width) -> {
            boolean narrow = width.doubleValue() > 0 && width.doubleValue() < this.stackBelow;
            if (narrow != stacked) {
                stacked = narrow;
                place();
            }
        });
    }

    private void place() {
        GridPane.setConstraints(side, 0, 0);
        GridPane.setConstraints(main, stacked ? 0 : 1, stacked ? 1 : 0);
        GridPane.setHgrow(main, Priority.ALWAYS);
        GridPane.setVgrow(main, Priority.ALWAYS);
    }
}
