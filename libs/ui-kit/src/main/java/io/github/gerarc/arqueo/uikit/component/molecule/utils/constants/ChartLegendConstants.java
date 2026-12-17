package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;
import javafx.css.PseudoClass;

/** Constants of {@link ChartLegend}. */
public final class ChartLegendConstants {

    private ChartLegendConstants() {
    }

    public static final double SWATCH_SIZE = 10;
    /** Longer names are cut with an ellipsis in the middle (the full name is in the tooltip). */
    public static final double NAME_MAX_WIDTH = 260;
    /** A vertical legend never wraps into a second column. */
    public static final double VERTICAL_WRAP = 100_000;
    /** The chart palette has this many colours; series beyond it start again from the first. */
    public static final int PALETTE_SIZE = 8;
    public static final int SOLO_CLICKS = 2;
    public static final String STYLE_CLASS = "uk-chart-legend";
    public static final String ENTRY_CLASS = "uk-legend-entry";
    public static final String SWATCH_CLASS = "uk-swatch";
    public static final String SHOW_ALL_CLASS = "uk-link-button";
    /** Pseudo-class of an entry whose series is hidden in the chart. */
    public static final PseudoClass OFF = PseudoClass.getPseudoClass("off");
}
