package io.github.gerarc.arqueo.domain.keybinding.api;

import java.util.Optional;

/** Puts one action, or all of them, back to their default shortcuts. */
public interface ResetKeybindingsServicePort {

    /** @param actionId the action to reset, or empty to reset every action */
    void resetKeybindings(Optional<String> actionId);
}
