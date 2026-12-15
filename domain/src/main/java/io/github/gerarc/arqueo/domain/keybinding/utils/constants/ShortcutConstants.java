package io.github.gerarc.arqueo.domain.keybinding.utils.constants;

import java.util.List;
import java.util.regex.Pattern;

/** Constants of {@code Shortcut}. */
public final class ShortcutConstants {

    private ShortcutConstants() {
    }

    /** Separates the parts of a shortcut text. */
    public static final String SEPARATOR = "+";

    /** Modifier names in the order a shortcut text writes them. */
    public static final List<String> MODIFIERS = List.of("ctrl", "alt", "shift", "meta");

    /** Modifiers that make a key safe to bind while the user is typing text (shift alone is not). */
    public static final List<String> COMMAND_MODIFIERS = List.of("ctrl", "alt", "meta");

    /** A key name as the DOM {@code KeyboardEvent.code} writes it: {@code KeyK}, {@code Digit1}, {@code F5}. */
    public static final Pattern KEY = Pattern.compile("[A-Z][A-Za-z0-9]*");

    /** The function keys can be bound without a modifier. */
    public static final Pattern FUNCTION_KEY = Pattern.compile("F([1-9]|1[0-2])");
}
