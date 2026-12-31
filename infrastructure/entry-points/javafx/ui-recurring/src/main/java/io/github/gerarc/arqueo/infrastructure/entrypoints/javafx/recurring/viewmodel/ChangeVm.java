package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** One change in a recurring charge. */
public record ChangeVm(String kind, Tone tone, String description, String facts) {
}
