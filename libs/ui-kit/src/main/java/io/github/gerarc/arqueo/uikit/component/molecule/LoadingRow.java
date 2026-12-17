package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.motion.Motion;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.scene.AccessibleRole;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.LINE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.LINE_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.PULSE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.PULSE_LOW;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.LoadingRowConstants.WIDTH_FRACTIONS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Placeholder lines shown while data loads, so the page keeps its shape instead of flashing empty. The lines pulse
 * softly while the placeholder is on screen, which tells a waiting page from a stuck one; with reduced motion they stay
 * still. Screen readers read it as "loading". Use {@link #shaped(double...)} to give the lines the widths of the
 * content they stand in for.
 */
public final class LoadingRow extends VBox {

    private final FadeTransition pulse = new FadeTransition(PULSE, this);

    public LoadingRow(int lines) {
        this(fractions(lines));
    }

    private LoadingRow(double[] widthFractions) {
        super(S);
        getStyleClass().add(STYLE_CLASS);
        setAccessibleRole(AccessibleRole.PROGRESS_INDICATOR);
        setAccessibleText(KitTexts.get(KitText.LOADING));
        for (double fraction : widthFractions) {
            Region line = new Region();
            line.getStyleClass().add(LINE_CLASS);
            line.setMinHeight(LINE_HEIGHT);
            line.setPrefHeight(LINE_HEIGHT);
            line.setMaxHeight(LINE_HEIGHT);
            line.maxWidthProperty().bind(widthProperty().multiply(fraction));
            getChildren().add(line);
        }
        pulse.setFromValue(1);
        pulse.setToValue(PULSE_LOW);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        // It only pulses while it can be seen: a hidden placeholder (its pane shows something else) costs nothing.
        sceneProperty().addListener((observable, previous, scene) -> updatePulse());
        visibleProperty().addListener((observable, previous, visible) -> updatePulse());
    }

    private void updatePulse() {
        if (getScene() != null && isVisible() && !Motion.isReduced()) {
            pulse.play();
        } else {
            pulse.stop();
            setOpacity(1);
        }
    }

    /** Placeholder lines of the given widths, each a fraction (0 to 1) of the available width. */
    public static LoadingRow shaped(double... widthFractions) {
        return new LoadingRow(widthFractions.length == 0 ? fractions(1) : widthFractions.clone());
    }

    private static double[] fractions(int lines) {
        double[] result = new double[Math.max(1, lines)];
        for (int i = 0; i < result.length; i++) {
            result[i] = WIDTH_FRACTIONS[i % WIDTH_FRACTIONS.length];
        }
        return result;
    }
}
