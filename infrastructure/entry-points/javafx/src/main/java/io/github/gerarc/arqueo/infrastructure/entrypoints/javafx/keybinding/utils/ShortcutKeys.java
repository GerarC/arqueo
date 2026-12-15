package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.NAMED_KEYS;

/** Translates between the neutral shortcut text of the domain and what JavaFX knows. */
public final class ShortcutKeys {

    private ShortcutKeys() {
    }

    /** The JavaFX combination of a shortcut, or empty when the key has no JavaFX equivalent. */
    public static Optional<KeyCodeCombination> toCombination(Shortcut shortcut) {
        String[] parts = shortcut.value().split("\\+");
        List<KeyCombination.Modifier> modifiers = new ArrayList<>();
        for (int index = 0; index < parts.length - 1; index++) {
            switch (parts[index]) {
                case "ctrl" -> modifiers.add(KeyCombination.SHORTCUT_DOWN);
                case "alt" -> modifiers.add(KeyCombination.ALT_DOWN);
                case "shift" -> modifiers.add(KeyCombination.SHIFT_DOWN);
                case "meta" -> modifiers.add(KeyCombination.META_DOWN);
                default -> {
                    return Optional.empty();
                }
            }
        }
        return keyCode(parts[parts.length - 1])
                .map(code -> new KeyCodeCombination(code, modifiers.toArray(new KeyCombination.Modifier[0])));
    }

    /**
     * The shortcut text a key press stands for, or empty for a press of a modifier alone or of a key with no name in
     * the neutral form.
     */
    public static Optional<String> fromEvent(KeyEvent event) {
        Optional<String> key = keyName(event.getCode());
        if (key.isEmpty()) {
            return Optional.empty();
        }
        List<String> parts = new ArrayList<>();
        if (event.isShortcutDown()) {
            parts.add("ctrl");
        }
        if (event.isAltDown()) {
            parts.add("alt");
        }
        if (event.isShiftDown()) {
            parts.add("shift");
        }
        parts.add(key.get());
        return Optional.of(String.join("+", parts));
    }

    /** What the user reads: {@code ctrl+shift+KeyK} as {@code Ctrl+Shift+K}. */
    public static String display(Shortcut shortcut) {
        List<String> shown = new ArrayList<>();
        for (String part : shortcut.value().split("\\+")) {
            shown.add(part.equals(part.toLowerCase()) ? Character.toUpperCase(part.charAt(0)) + part.substring(1)
                    : part.startsWith("Key") && part.length() == 4 ? part.substring(3)
                    : part.startsWith("Digit") ? part.substring(5) : part);
        }
        return String.join("+", shown);
    }

    private static Optional<String> keyName(KeyCode code) {
        String name = code.getName();
        if (code.isLetterKey()) {
            return Optional.of("Key" + name.toUpperCase());
        }
        if (code.isDigitKey() && name.length() == 1) {
            return Optional.of("Digit" + name);
        }
        if (code.isFunctionKey() && name.matches("F([1-9]|1[0-2])")) {
            return Optional.of(name);
        }
        return Optional.ofNullable(NAMED_KEYS.get(code));
    }

    private static Optional<KeyCode> keyCode(String name) {
        if (name.startsWith("Key") && name.length() == 4) {
            return Optional.of(KeyCode.valueOf(name.substring(3)));
        }
        if (name.startsWith("Digit") && name.length() == 6) {
            return Optional.of(KeyCode.valueOf("DIGIT" + name.substring(5)));
        }
        if (name.matches("F([1-9]|1[0-2])")) {
            return Optional.of(KeyCode.valueOf(name));
        }
        return NAMED_KEYS.entrySet().stream().filter(entry -> entry.getValue().equals(name))
                .map(java.util.Map.Entry::getKey).findFirst();
    }
}
