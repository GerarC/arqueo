package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants;

import javafx.scene.input.KeyCode;

import java.util.Map;

/** Constants of the shortcut settings and of the JavaFX side of the shortcut text. */
public final class KeybindingConstants {

    private KeybindingConstants() {
    }

    public static final double GAP = 8;
    public static final double LABEL_WIDTH = 260;
    public static final double KEY_WIDTH = 180;

    /** Action ids of the window's own actions; the view actions are {@code view.<name>}. */
    public static final String ACTION_PALETTE = "palette.open";
    public static final String ACTION_LEFT_PANEL = "panel.left.toggle";
    public static final String ACTION_RIGHT_PANEL = "panel.right.toggle";
    public static final String ACTION_PRIVACY = "privacy.toggle";
    public static final String ACTION_SETTINGS = "settings.open";
    public static final String ACTION_CLASSIFY = "classification";
    public static final String VIEW_ACTION_PREFIX = "view.";
    /** Prefix of the action that opens a view a plugin contributed; the rest is the id of the view. */
    public static final String PLUGIN_VIEW_ACTION_PREFIX = "plugin.view.";

    /** Punctuation and special keys, named as the DOM {@code KeyboardEvent.code} names them. */
    public static final Map<KeyCode, String> NAMED_KEYS = Map.ofEntries(
            Map.entry(KeyCode.COMMA, "Comma"), Map.entry(KeyCode.PERIOD, "Period"),
            Map.entry(KeyCode.SLASH, "Slash"), Map.entry(KeyCode.BACK_SLASH, "Backslash"),
            Map.entry(KeyCode.MINUS, "Minus"), Map.entry(KeyCode.EQUALS, "Equal"),
            Map.entry(KeyCode.SEMICOLON, "Semicolon"), Map.entry(KeyCode.QUOTE, "Quote"),
            Map.entry(KeyCode.BACK_QUOTE, "Backquote"), Map.entry(KeyCode.OPEN_BRACKET, "BracketLeft"),
            Map.entry(KeyCode.CLOSE_BRACKET, "BracketRight"), Map.entry(KeyCode.SPACE, "Space"),
            Map.entry(KeyCode.ENTER, "Enter"), Map.entry(KeyCode.TAB, "Tab"),
            Map.entry(KeyCode.UP, "ArrowUp"), Map.entry(KeyCode.DOWN, "ArrowDown"),
            Map.entry(KeyCode.LEFT, "ArrowLeft"), Map.entry(KeyCode.RIGHT, "ArrowRight"),
            Map.entry(KeyCode.HOME, "Home"), Map.entry(KeyCode.END, "End"),
            Map.entry(KeyCode.PAGE_UP, "PageUp"), Map.entry(KeyCode.PAGE_DOWN, "PageDown"));
}
