package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.LINE_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.WIDTH_FRACTIONS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Placeholder lines shown while data loads, so the page keeps its shape instead of flashing empty. It does not
 * animate: a static placeholder costs nothing per frame.
 */
public final class LoadingRow extends VBox {

    public LoadingRow(int lines) {
        super(S);
        getStyleClass().add("uk-loading");
        for (int i = 0; i < Math.max(1, lines); i++) {
            Region line = new Region();
            line.getStyleClass().add("uk-skeleton");
            line.setMinHeight(LINE_HEIGHT);
            line.setPrefHeight(LINE_HEIGHT);
            line.setMaxHeight(LINE_HEIGHT);
            double fraction = WIDTH_FRACTIONS[i % WIDTH_FRACTIONS.length];
            line.maxWidthProperty().bind(widthProperty().multiply(fraction));
            getChildren().add(line);
        }
    }
}
