package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** The neutral shortcut text and what JavaFX and the user see. */
class ShortcutKeysTest {

    @Test
    void lettersDigitsAndPunctuationMapToJavaFxKeys() {
        assertThat(ShortcutKeys.toCombination(Shortcut.parse("ctrl+shift+KeyK"))).contains(
                new KeyCodeCombination(KeyCode.K, KeyCombination.SHORTCUT_DOWN, KeyCombination.SHIFT_DOWN));
        assertThat(ShortcutKeys.toCombination(Shortcut.parse("ctrl+Digit0")))
                .contains(new KeyCodeCombination(KeyCode.DIGIT0, KeyCombination.SHORTCUT_DOWN));
        assertThat(ShortcutKeys.toCombination(Shortcut.parse("alt+Comma")))
                .contains(new KeyCodeCombination(KeyCode.COMMA, KeyCombination.ALT_DOWN));
        assertThat(ShortcutKeys.toCombination(Shortcut.parse("F5"))).contains(new KeyCodeCombination(KeyCode.F5));
    }

    @Test
    void aKeyJavaFxDoesNotKnowGivesNoCombination() {
        assertThat(ShortcutKeys.toCombination(Shortcut.parse("ctrl+KeyÑ".replace("Ñ", "Zz")))).isEmpty();
    }

    @Test
    void theUserReadsTheShortcutInPlainWords() {
        assertThat(ShortcutKeys.display(Shortcut.parse("ctrl+shift+KeyK"))).isEqualTo("Ctrl+Shift+K");
        assertThat(ShortcutKeys.display(Shortcut.parse("ctrl+Digit1"))).isEqualTo("Ctrl+1");
        assertThat(ShortcutKeys.display(Shortcut.parse("alt+ArrowUp"))).isEqualTo("Alt+ArrowUp");
    }
}
