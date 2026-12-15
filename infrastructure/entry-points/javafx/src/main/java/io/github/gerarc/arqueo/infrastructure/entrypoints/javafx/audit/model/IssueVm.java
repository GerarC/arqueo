package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** A finding about a document. */
public record IssueVm(String shaPrefix, String severityText, Tone severityTone, String text) {
}
