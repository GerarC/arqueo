package io.github.gerarc.arqueo.uikit.util.motion;

/**
 * Whether the interface should avoid movement (fades, shimmering placeholders). Components that animate ask here
 * and fall back to a static look when it says so.
 */
public final class Motion {

    private static volatile boolean reduced;

    private Motion() {
    }

    public static void setReduced(boolean value) {
        reduced = value;
    }

    public static boolean isReduced() {
        return reduced;
    }
}
