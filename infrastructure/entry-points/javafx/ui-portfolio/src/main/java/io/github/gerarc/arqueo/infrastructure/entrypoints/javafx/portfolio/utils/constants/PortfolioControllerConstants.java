package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants;

/** Constants of PortfolioController. */
public final class PortfolioControllerConstants {

    private PortfolioControllerConstants() {
    }

    public static final double GAP = 16;

    public static final double CHART_HEIGHT = 300;

    public static final double TILE_MIN_WIDTH = 220;

    /** Height of the header and of one row of the holdings table, and the least it is drawn with. */
    public static final double TABLE_HEADER = 44;

    public static final double TABLE_ROW = 36;

    public static final double TABLE_MIN_HEIGHT = 120;

    /** The distribution bar: its thickness and the corner radius of its segments. */
    public static final double BAR_HEIGHT = 16;
    public static final double BAR_RADIUS = 4;
    /** Positions of one kind are drawn in softer shades of its colour: each is this much lighter, down to the floor. */
    public static final double SHADE_STEP = 0.22;
    public static final double SHADE_FLOOR = 0.4;
    /** The least width of a segment of the distribution bar, in percent, so a small kind can still be pointed at. */
    public static final double MIN_SEGMENT_PERCENT = 2.5;
    public static final double MIN_COLUMN_WIDTH = 420;
    /** Shown where a figure is missing. */
    public static final String DASH = "-";
}
