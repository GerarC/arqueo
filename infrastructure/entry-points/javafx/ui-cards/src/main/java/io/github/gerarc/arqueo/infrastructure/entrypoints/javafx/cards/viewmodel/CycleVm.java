package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** One cut in the payment history of a card. */
public record CycleVm(String title, String facts, String verdict, Tone tone) {
}
