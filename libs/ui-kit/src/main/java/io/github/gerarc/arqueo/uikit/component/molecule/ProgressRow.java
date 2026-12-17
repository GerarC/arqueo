package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A progress bar with a line of text beside it ("3 of 10 files"). The bar grows to the width that is left. The value is
 * a fraction from 0 to 1, or negative for "working, length unknown". It is read out with its text.
 */
public class ProgressRow extends HBox {

    private final ProgressBar bar = new ProgressBar(0);
    private final Label text = new Label();

    @SuppressWarnings("this-escape")
    public ProgressRow() {
        super(S);
        setAlignment(Pos.CENTER_LEFT);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        text.getStyleClass().add("uk-muted");
        getChildren().addAll(bar, text);
        getStyleClass().add("uk-progress-row");
    }

    /** Sets the bar and the text beside it. */
    public void show(double fraction, String label) {
        bar.setProgress(fraction);
        text.setText(label);
        setAccessibleText(label);
    }

    public ProgressBar bar() {
        return bar;
    }
}
