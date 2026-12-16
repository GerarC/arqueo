package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model;

/** One place the movement appears. */
public record SourceVm(String periodText, String documentPrefix, String documentFull, String positionText,
        String description, String balanceText) {
}
