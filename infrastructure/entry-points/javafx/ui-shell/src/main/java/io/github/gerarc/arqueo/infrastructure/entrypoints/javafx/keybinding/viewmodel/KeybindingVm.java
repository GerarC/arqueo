package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.viewmodel;

/**
 * One row of the shortcuts card.
 *
 * @param actionId   the action
 * @param label      what the action does, translated
 * @param shortcut   the shortcut in effect as the user reads it, or empty for none
 * @param customized whether the user changed it from the default
 */
public record KeybindingVm(String actionId, String label, String shortcut, boolean customized) {
}
