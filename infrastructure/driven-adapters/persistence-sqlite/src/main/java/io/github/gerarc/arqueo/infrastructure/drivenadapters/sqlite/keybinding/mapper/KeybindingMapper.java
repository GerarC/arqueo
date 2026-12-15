package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.mapper;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.model.KeybindingRow;

import java.util.Optional;

/** Row to domain. */
public final class KeybindingMapper {

    public KeybindingOverride toOverride(KeybindingRow row) {
        return new KeybindingOverride(row.actionId(), Optional.ofNullable(row.shortcut()).map(Shortcut::new));
    }
}
