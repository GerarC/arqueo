package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/**
 * One file of an import run, ready for the screen. The file name is shown on screen only and is never stored or logged.
 */
public record ImportRowVm(int position, String fileName, String statusText, Tone tone, String detailText) {
}
