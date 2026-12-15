package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

/** The spending of one category in two periods, with its label already resolved. */
public record CategoryChangeVm(String label, double current, double previous, double difference, Double ratio) {
}
