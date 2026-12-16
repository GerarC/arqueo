package io.github.gerarc.arqueo.domain.keybinding.api;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;

import java.util.List;

/** Lists every action with the shortcut it has now. */
public interface ListKeybindingsServicePort {

    List<KeybindingEntry> listKeybindings();
}
