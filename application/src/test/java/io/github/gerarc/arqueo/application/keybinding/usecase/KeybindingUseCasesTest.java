package io.github.gerarc.arqueo.application.keybinding.usecase;

import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Listing, changing and resetting shortcuts against an in-memory store. */
class KeybindingUseCasesTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");

    private final List<KeybindingOverride> stored = new ArrayList<>();
    private final KeybindingQueryPort queries = () -> List.copyOf(stored);
    private final KeybindingCommandPort commands = new KeybindingCommandPort() {
        @Override
        public void save(KeybindingOverride override, Instant at) {
            delete(override.actionId(), at);
            stored.add(override);
        }

        @Override
        public void delete(String actionId, Instant at) {
            stored.removeIf(existing -> existing.actionId().equals(actionId));
        }

        @Override
        public void deleteAll(Instant at) {
            stored.clear();
        }
    };
    private final KeybindingRegistry registry = new KeybindingRegistry();
    private final SetKeybindingUseCase set = new SetKeybindingUseCase(registry, queries, commands, () -> AT);
    private final ListKeybindingsUseCase list = new ListKeybindingsUseCase(registry, queries);

    KeybindingUseCasesTest() {
        registry.register(new KeybindingAction("one", Optional.empty(), Optional.of(Shortcut.parse("ctrl+Digit1"))));
        registry.register(new KeybindingAction("two", Optional.empty(), Optional.of(Shortcut.parse("ctrl+Digit2"))));
        registry.register(new KeybindingAction("none", Optional.empty(), Optional.empty()));
    }

    private Optional<Shortcut> shortcutOf(String id) {
        return list.listKeybindings().stream().filter(entry -> entry.action().id().equals(id))
                .map(KeybindingEntry::shortcut).findFirst().orElseThrow();
    }

    @Test
    void anActionKeepsItsDefaultUntilTheUserChangesIt() {
        assertThat(shortcutOf("one")).contains(Shortcut.parse("ctrl+Digit1"));

        set.setKeybinding("one", Optional.of(Shortcut.parse("ctrl+shift+KeyK")));

        assertThat(shortcutOf("one")).contains(Shortcut.parse("ctrl+shift+KeyK"));
        assertThat(list.listKeybindings()).filteredOn(entry -> entry.customized()).hasSize(1);
    }

    @Test
    void takingAShortcutAnotherActionUsesIsAConflictAndChangesNothing() {
        assertThatThrownBy(() -> set.setKeybinding("one", Optional.of(Shortcut.parse("ctrl+Digit2"))))
                .isInstanceOf(InvalidKeybindingException.class)
                .satisfies(error -> assertThat(((InvalidKeybindingException) error).params())
                        .containsEntry("reason", "conflictsWith").containsEntry("with", "two"));
        assertThat(stored).isEmpty();
    }

    @Test
    void removingAShortcutFreesItForAnotherAction() {
        set.setKeybinding("two", Optional.empty());

        set.setKeybinding("none", Optional.of(Shortcut.parse("ctrl+Digit2")));

        assertThat(shortcutOf("two")).isEmpty();
        assertThat(shortcutOf("none")).contains(Shortcut.parse("ctrl+Digit2"));
    }

    @Test
    void settingTheDefaultAgainStoresNoChoice() {
        set.setKeybinding("one", Optional.of(Shortcut.parse("ctrl+shift+KeyK")));

        set.setKeybinding("one", Optional.of(Shortcut.parse("ctrl+Digit1")));

        assertThat(stored).isEmpty();
    }

    @Test
    void anUnknownActionIsRejected() {
        assertThatThrownBy(() -> set.setKeybinding("missing", Optional.empty()))
                .isInstanceOf(InvalidKeybindingException.class);
    }

    @Test
    void resettingOneOrAllRestoresTheDefaults() {
        set.setKeybinding("one", Optional.of(Shortcut.parse("ctrl+shift+KeyK")));
        set.setKeybinding("two", Optional.empty());
        ResetKeybindingsUseCase reset = new ResetKeybindingsUseCase(commands, () -> AT);

        reset.resetKeybindings(Optional.of("one"));
        assertThat(shortcutOf("one")).contains(Shortcut.parse("ctrl+Digit1"));
        assertThat(shortcutOf("two")).isEmpty();

        reset.resetKeybindings(Optional.empty());
        assertThat(shortcutOf("two")).contains(Shortcut.parse("ctrl+Digit2"));
    }
}
