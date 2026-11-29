package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** The end of an import run: the counts and the sentence that tells them. */
public record ImportSummaryVm(String text, Tone tone, int total, int imported, int alreadyImported, int failed,
        int unsupported) {
}
