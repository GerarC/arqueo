package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

/** Constants of DonutChart. */
public final class DonutChartConstants {

    private DonutChartConstants() {
    }

    /** The square the ring fits in, and the thickness of the ring. */
    public static final double SIDE = 200;
    public static final double THICKNESS = 26;

    /** The least angle a slice is drawn with, in degrees, so a tiny share can still be seen and pointed at. */
    public static final double MIN_ANGLE = 4;

    /** The gap between slices, in degrees, and how far the slice under the pointer moves out, in pixels. */
    public static final double GAP_ANGLE = 1.2;
    public static final double POP = 6;

    public static final double FULL_CIRCLE = 360;
    public static final double START_ANGLE = 90;

    /** The widest a name in the legend grows before it is cut at its end. */
    public static final double NAME_MAX_WIDTH = 220;
    public static final double LEGEND_ROW_GAP = 6;

    public static final double LEGEND_MIN_WIDTH = 170;
    public static final double NAME_MIN_WIDTH = 70;

    /** The type of the total in the centre shrinks from the largest to the smallest size so that it fits the hole. */
    public static final double CENTRE_MAX_FONT = 18;
    public static final double CENTRE_MIN_FONT = 11;
    /** Width of one character of the monospaced font, as a fraction of its size. */
    public static final double CENTRE_CHAR_WIDTH = 0.62;
}
