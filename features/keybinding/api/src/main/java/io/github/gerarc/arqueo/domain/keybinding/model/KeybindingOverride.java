package io.github.gerarc.arqueo.domain.keybinding.model;

import java.util.Objects;
import java.util.Optional;

/**
 * What the user chose for an action instead of its default.
 *
 * @param actionId the action
 * @param shortcut the shortcut chosen, or empty when the user removed it (the action has none)
 */
public record KeybindingOverride(String actionId, Optional<Shortcut> shortcut) {

    public KeybindingOverride {
        Objects.requireNonNull(actionId, "actionId");
        Objects.requireNonNull(shortcut, "shortcut");
    }
}
