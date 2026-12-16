package io.github.gerarc.arqueo.domain.keybinding.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Something a shortcut can trigger.
 *
 * @param id              stable identifier, for example {@code view.accounts}
 * @param title           the text to show when the frontend does not know the action by its id (a plugin's), or empty
 * @param defaultShortcut the shortcut it has until the user changes it, or empty for none
 */
public record KeybindingAction(String id, Optional<String> title, Optional<Shortcut> defaultShortcut) {

    public KeybindingAction {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(defaultShortcut, "defaultShortcut");
    }
}
