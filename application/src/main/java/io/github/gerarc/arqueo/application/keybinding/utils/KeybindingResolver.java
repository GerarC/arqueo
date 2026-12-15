package io.github.gerarc.arqueo.application.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Works out the shortcut each action has: the user's choice when there is one, else the default. Pure. */
public final class KeybindingResolver {

    private KeybindingResolver() {
    }

    public static List<KeybindingEntry> resolve(List<KeybindingAction> actions, List<KeybindingOverride> overrides) {
        Map<String, Optional<Shortcut>> chosen = new HashMap<>();
        overrides.forEach(override -> chosen.put(override.actionId(), override.shortcut()));
        return actions.stream().map(action -> chosen.containsKey(action.id())
                ? new KeybindingEntry(action, chosen.get(action.id()), true)
                : new KeybindingEntry(action, action.defaultShortcut(), false)).toList();
    }
}
