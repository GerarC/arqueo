package io.github.gerarc.arqueo.domain.keybinding.model;

import io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The neutral shortcut text: canonical order, and the rules that keep typing safe. */
class ShortcutTest {

    @Test
    void modifiersAreWrittenInCanonicalOrderWhateverTheInputOrderOrCase() {
        assertThat(Shortcut.parse("Shift+CTRL+KeyK").value()).isEqualTo("ctrl+shift+KeyK");
    }

    @Test
    void functionKeysNeedNoModifier() {
        assertThat(Shortcut.parse("F5").value()).isEqualTo("F5");
    }

    @Test
    void aLetterAloneOrWithOnlyShiftWouldStealTypingSoItIsRejected() {
        assertThatThrownBy(() -> Shortcut.parse("KeyK")).isInstanceOf(InvalidKeybindingException.class);
        assertThatThrownBy(() -> Shortcut.parse("shift+KeyK")).isInstanceOf(InvalidKeybindingException.class);
    }

    @Test
    void malformedTextIsRejected() {
        for (String text : new String[] {"", "ctrl+", "ctrl+ctrl+KeyK", "ctrl+KeyK+KeyL", "ctrl+k!"}) {
            assertThatThrownBy(() -> Shortcut.parse(text)).as(text).isInstanceOf(InvalidKeybindingException.class);
        }
    }
}
