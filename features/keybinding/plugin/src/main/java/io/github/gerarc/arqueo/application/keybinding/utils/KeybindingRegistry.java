package io.github.gerarc.arqueo.application.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The actions a frontend offers, with their default shortcuts. The frontend fills it when it starts (and a plugin's
 * actions are added to it later); the use cases read it.
 */
public final class KeybindingRegistry {

    private final List<KeybindingAction> actions = new ArrayList<>();

    /** Adds an action; an id that is already registered is a programming error. */
    public synchronized void register(KeybindingAction action) {
        Objects.requireNonNull(action, "action");
        if (find(action.id()).isPresent()) {
            throw new IllegalArgumentException("Two actions share the id " + action.id());
        }
        actions.add(action);
    }

    /** Removes the action with that id (a plugin that was stopped); nothing when there is none. */
    public synchronized void unregister(String id) {
        actions.removeIf(action -> action.id().equals(id));
    }

    public synchronized List<KeybindingAction> actions() {
        return List.copyOf(actions);
    }

    public synchronized Optional<KeybindingAction> find(String id) {
        return actions.stream().filter(action -> action.id().equals(id)).findFirst();
    }
}
