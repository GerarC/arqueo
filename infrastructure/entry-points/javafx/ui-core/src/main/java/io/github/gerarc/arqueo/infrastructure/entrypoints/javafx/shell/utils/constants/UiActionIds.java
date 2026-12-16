package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants;

/** The ids of the actions of the window itself, which shortcuts and the palette run. */
public final class UiActionIds {

    public static final String PALETTE = "palette.open";
    public static final String LEFT_PANEL = "panel.left.toggle";
    public static final String RIGHT_PANEL = "panel.right.toggle";
    public static final String PRIVACY = "privacy.toggle";
    public static final String SETTINGS = "settings.open";
    /** Prefix of the action that shows a view; the rest is the id of the view. */
    public static final String VIEW_PREFIX = "view.";
    /** Prefix of the action that opens a view a user plugin contributed; the rest is the id of the view. */
    public static final String PLUGIN_VIEW_PREFIX = "plugin.view.";

    private UiActionIds() {
    }
}
