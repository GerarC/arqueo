package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.Optional;

/** One cut in the payment history of a card. */
public record CycleVm(String cut, Optional<String> due, String asked, Optional<String> minimum, String paid, Optional<String> interest,
        String verdict, Tone tone) {
}
