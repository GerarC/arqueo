package io.github.gerarc.arqueo.domain.keybinding.spi;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;

import java.time.Instant;

/** Writes what the user chose. */
public interface KeybindingCommandPort {

    /** Keeps the choice for the action, replacing an earlier one. */
    void save(KeybindingOverride override, Instant at);

    /** Forgets the choice for the action (it goes back to its default). */
    void delete(String actionId, Instant at);

    /** Forgets every choice. */
    void deleteAll(Instant at);
}
