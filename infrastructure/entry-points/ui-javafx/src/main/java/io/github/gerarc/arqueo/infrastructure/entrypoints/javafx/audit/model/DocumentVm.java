package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** A document of the store. */
public record DocumentVm(String shaPrefix, String statusText, Tone statusTone, String parserText, int attempts) {
}
