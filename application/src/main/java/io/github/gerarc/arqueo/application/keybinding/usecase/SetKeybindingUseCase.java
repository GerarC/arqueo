package io.github.gerarc.arqueo.application.keybinding.usecase;

import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingResolver;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.keybinding.exception.InvalidKeybindingException;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Objects;
import java.util.Optional;

/**
 * Gives an action a shortcut. Another action that already uses it is a conflict, not a silent steal. A shortcut equal
 * to the default (or no shortcut where there is no default) is stored as "no choice".
 */
public final class SetKeybindingUseCase implements SetKeybindingServicePort {

    private final KeybindingRegistry registry;
    private final KeybindingQueryPort queries;
    private final KeybindingCommandPort commands;
    private final ClockPort clock;

    public SetKeybindingUseCase(KeybindingRegistry registry, KeybindingQueryPort queries,
            KeybindingCommandPort commands, ClockPort clock) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.commands = Objects.requireNonNull(commands, "commands");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void setKeybinding(String actionId, Optional<Shortcut> shortcut) {
        Objects.requireNonNull(actionId, "actionId");
        Objects.requireNonNull(shortcut, "shortcut");
        KeybindingAction action = registry.find(actionId)
                .orElseThrow(() -> new InvalidKeybindingException("unknownAction"));
        if (shortcut.isPresent()) {
            for (KeybindingEntry other : KeybindingResolver.resolve(registry.actions(), queries.findAll())) {
                if (!other.action().id().equals(actionId) && other.shortcut().equals(shortcut)) {
                    throw new InvalidKeybindingException("conflictsWith", other.action().id());
                }
            }
        }
        if (shortcut.equals(action.defaultShortcut())) {
            commands.delete(actionId, clock.now());
        } else {
            commands.save(new KeybindingOverride(actionId, shortcut), clock.now());
        }
    }
}
