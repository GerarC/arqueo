package io.github.gerarc.arqueo.domain.keybinding.spi;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;

import java.util.List;

/** Reads what the user chose. */
public interface KeybindingQueryPort {

    List<KeybindingOverride> findAll();
}
