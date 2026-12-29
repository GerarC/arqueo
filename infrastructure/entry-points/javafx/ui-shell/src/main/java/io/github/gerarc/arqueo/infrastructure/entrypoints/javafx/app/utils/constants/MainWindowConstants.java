package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants;

/** Constants of {@link MainWindow}. */
public final class MainWindowConstants {

    private MainWindowConstants() {
    }

    /** Below this window width the filters panel folds itself (until the window is wide again). */
    public static final double NARROW_WIDTH = 1200;
    /** Below this the navigation folds too. */
    public static final double COMPACT_WIDTH = 1000;
    /** Under this width the window is laid out as on a phone: the side panels are drawers. */
    public static final double PHONE_WIDTH = 700;

    /** Width of the icon rail that stays at the edge of a folded side panel. */
    public static final double RAIL_WIDTH = 44;
}
