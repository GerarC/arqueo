package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.ChartLegend;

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
}
