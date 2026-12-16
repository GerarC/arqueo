package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.time.LocalDate;

/** One point of a position line. */
public record PointVm(LocalDate date, double value) {
}
