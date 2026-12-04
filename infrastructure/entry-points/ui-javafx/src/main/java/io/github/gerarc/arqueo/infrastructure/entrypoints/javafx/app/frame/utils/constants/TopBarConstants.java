package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.TopBar;

/** Constants of {@link TopBar}. */
public final class TopBarConstants {

    private TopBarConstants() {
    }

    public static final double TITLE_MIN_WIDTH = 80;
    public static final double SEARCH_MIN_WIDTH = 160;
    public static final double SEARCH_PREF_WIDTH = 320;
    public static final double SEARCH_MAX_WIDTH = 420;
    /** The key combination that opens the command palette (it is registered in PanelLayout). */
    public static final String SEARCH_SHORTCUT = "Ctrl+K";
}
