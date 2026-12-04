package io.github.gerarc.arqueo.uikit.theme.utils.constants;

/**
 * The spacing scale of the whole application, in pixels. Java code uses these values for gaps and paddings; the
 * stylesheet uses the same numbers (JavaFX CSS cannot share size variables), so a layout never invents its own.
 */
public final class SpacingConstants {

    private SpacingConstants() {
    }

    /** Between an icon and its text, or two tightly related labels. */
    public static final double XS = 4;
    /** Between controls of one group and between a label and its field. */
    public static final double S = 8;
    /** Between the parts of one panel. */
    public static final double M = 12;
    /** Panel padding and the gap between panels. */
    public static final double L = 16;
    /** Between the major regions of a page. */
    public static final double XL = 24;
}
