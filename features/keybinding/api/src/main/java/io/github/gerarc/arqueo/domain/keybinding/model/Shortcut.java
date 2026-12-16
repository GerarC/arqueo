package io.github.gerarc.arqueo.domain.keybinding.model;

import io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static io.github.gerarc.arqueo.domain.keybinding.utils.constants.ShortcutConstants.COMMAND_MODIFIERS;
import static io.github.gerarc.arqueo.domain.keybinding.utils.constants.ShortcutConstants.FUNCTION_KEY;
import static io.github.gerarc.arqueo.domain.keybinding.utils.constants.ShortcutConstants.KEY;
import static io.github.gerarc.arqueo.domain.keybinding.utils.constants.ShortcutConstants.MODIFIERS;
import static io.github.gerarc.arqueo.domain.keybinding.utils.constants.ShortcutConstants.SEPARATOR;

/**
 * A keyboard shortcut written the same way on every frontend: the modifiers ({@code ctrl}, {@code alt},
 * {@code shift}, {@code meta}) in that order, then a key named as the DOM {@code KeyboardEvent.code} does, for example
 * {@code ctrl+shift+KeyK} or {@code ctrl+Digit1}. {@code ctrl} is the primary modifier: a frontend may show it as Cmd.
 * A shortcut needs ctrl, alt or meta (so it never takes a key the user types text with), except the function keys.
 *
 * @param value the canonical text
 */
public record Shortcut(String value) {

    public Shortcut {
        Objects.requireNonNull(value, "value");
    }

    /** Reads a shortcut text (modifiers in any order, any case for them) into its canonical form. */
    public static Shortcut parse(String text) {
        Objects.requireNonNull(text, "text");
        List<String> modifiers = new ArrayList<>();
        String key = null;
        for (String part : text.strip().split("\\" + SEPARATOR, -1)) {
            String token = part.strip();
            String lower = token.toLowerCase(Locale.ROOT);
            if (MODIFIERS.contains(lower) && key == null) {
                if (modifiers.contains(lower)) {
                    throw new InvalidKeybindingException("malformed");
                }
                modifiers.add(lower);
            } else if (key == null && KEY.matcher(token).matches()) {
                key = token;
            } else {
                throw new InvalidKeybindingException("malformed");
            }
        }
        if (key == null) {
            throw new InvalidKeybindingException("malformed");
        }
        boolean hasCommandModifier = modifiers.stream().anyMatch(COMMAND_MODIFIERS::contains);
        if (!hasCommandModifier && !FUNCTION_KEY.matcher(key).matches()) {
            throw new InvalidKeybindingException("needsModifier");
        }
        List<String> ordered = new ArrayList<>(MODIFIERS.stream().filter(modifiers::contains).toList());
        ordered.add(key);
        return new Shortcut(String.join(SEPARATOR, ordered));
    }
}
