package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants;

/** Constants of {@link LayoutPreference}. */
public final class LayoutPreferenceConstants {

    private LayoutPreferenceConstants() {
    }

    public static final String LEFT_KEY = "layout.leftExpanded";

    public static final String RIGHT_KEY = "layout.rightExpanded";

    public static final String LEFT_WIDTH_KEY = "layout.leftWidth";

    public static final String RIGHT_WIDTH_KEY = "layout.rightWidth";

    /** Saved widths outside these ranges are ignored. */
    public static final double MIN_SAVED_WIDTH = 200;

    public static final double MAX_SAVED_WIDTH = 800;
}
