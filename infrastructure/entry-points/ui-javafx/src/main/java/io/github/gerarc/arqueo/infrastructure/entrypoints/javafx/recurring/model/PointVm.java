package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model;

import java.time.LocalDate;

/** One point of the projected balance line. */
public record PointVm(LocalDate date, double value) {
}
