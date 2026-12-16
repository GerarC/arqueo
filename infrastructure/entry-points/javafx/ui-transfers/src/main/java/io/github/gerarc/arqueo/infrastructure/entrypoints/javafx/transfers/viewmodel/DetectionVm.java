package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel;

/** The outcome of a detection run: matches it created and active matches in total. */
public record DetectionVm(int created, int active) {
}
