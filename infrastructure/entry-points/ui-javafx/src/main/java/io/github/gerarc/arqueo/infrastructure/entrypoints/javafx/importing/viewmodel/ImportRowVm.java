package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.nio.file.Path;

/**
 * One file of an import run, ready for the screen. The file name is shown on screen only and is never stored or logged;
 * {@code source} is kept in memory so a failed file can be retried.
 */
public record ImportRowVm(int position, String fileName, String statusText, Tone tone, String detailText,
        Path source, boolean failed) {
}
