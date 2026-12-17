package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.LoadingRow;
import javafx.util.Duration;

/** Constants of {@link LoadingRow}. */
public final class LoadingRowConstants {

    private LoadingRowConstants() {
    }

    public static final double LINE_HEIGHT = 12;
    /** Widths of the placeholder lines as a fraction of the available width; they repeat when there are more lines. */
    public static final double[] WIDTH_FRACTIONS = {1.0, 0.82, 0.64};
    public static final String STYLE_CLASS = "uk-loading";
    public static final String LINE_CLASS = "uk-skeleton";
    public static final double PULSE_LOW = 0.45;
    public static final Duration PULSE = Duration.millis(900);
}
