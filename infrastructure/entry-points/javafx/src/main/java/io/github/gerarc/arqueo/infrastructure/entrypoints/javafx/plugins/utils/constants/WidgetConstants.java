package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants;

/** Constants of the renderer of plugin widgets. */
public final class WidgetConstants {

    private WidgetConstants() {
    }

    /** Prefix of the id of the view that shows a widget. */
    public static final String VIEW_ID_PREFIX = "widget-";

    /** Style class of the empty and failed notices. */
    public static final String NOTICE_STYLE = "uk-muted";

    /** Size of a square of the calendar heat map. */
    public static final double CALENDAR_CELL = 16;

    /** Gap between the squares of the calendar heat map. */
    public static final double CALENDAR_GAP = 3;

    /** Opacity of the emptiest square that still has a value. */
    public static final double CALENDAR_MIN_OPACITY = 0.2;

    /** Style class of the squares of the calendar heat map. */
    public static final String CALENDAR_STYLE = "uk-accent-fill";

    /** Pixels per kind of widget size: height of the content area. */
    public static final double SMALL_HEIGHT = 120;
    public static final double MEDIUM_HEIGHT = 260;
    public static final double LARGE_HEIGHT = 420;
}
