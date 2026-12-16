package io.github.gerarc.arqueo.domain.keybinding.api;

import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;

import java.util.Optional;

/** Gives an action a shortcut, or removes its shortcut. */
public interface SetKeybindingServicePort {

    /**
     * @param actionId the action
     * @param shortcut the new shortcut, or empty to leave the action without one
     * @throws io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException when the action is
     *         unknown or another action already uses the shortcut
     */
    void setKeybinding(String actionId, Optional<Shortcut> shortcut);
}
