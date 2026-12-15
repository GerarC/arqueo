package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.model;

/** A row of the keybinding table; {@code shortcut} is null when the user removed the shortcut. */
public record KeybindingRow(String actionId, String shortcut) {
}
