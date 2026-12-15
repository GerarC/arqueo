package io.github.gerarc.arqueo.domain.keybinding.model;

import java.util.Objects;
import java.util.Optional;

/**
 * An action with the shortcut it has now.
 *
 * @param action     the action
 * @param shortcut   the shortcut in effect, or empty for none
 * @param customized whether the user changed it from the default
 */
public record KeybindingEntry(KeybindingAction action, Optional<Shortcut> shortcut, boolean customized) {

    public KeybindingEntry {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(shortcut, "shortcut");
    }
}
