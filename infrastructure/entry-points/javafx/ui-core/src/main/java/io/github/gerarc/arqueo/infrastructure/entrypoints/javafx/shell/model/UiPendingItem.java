package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/**
 * One thing waiting for the user, as a module reports it for the "to resolve" window.
 *
 * @param tone        how much it matters
 * @param text        what it is, already translated
 * @param actionLabel the text of the button that deals with it
 * @param action      deals with it
 */
public record UiPendingItem(Tone tone, String text, String actionLabel, Runnable action) {
}
