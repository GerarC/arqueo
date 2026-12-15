package io.github.gerarc.arqueo.application.keybinding.usecase;

import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.Optional;

/** Forgets the user's choice for one action, or for all of them. */
public final class ResetKeybindingsUseCase implements ResetKeybindingsServicePort {

    private final KeybindingCommandPort commands;
    private final ClockPort clock;

    public ResetKeybindingsUseCase(KeybindingCommandPort commands, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void resetKeybindings(Optional<String> actionId) {
        Objects.requireNonNull(actionId, "actionId");
        if (actionId.isPresent()) {
            commands.delete(actionId.get(), clock.now());
        } else {
            commands.deleteAll(clock.now());
        }
    }
}
