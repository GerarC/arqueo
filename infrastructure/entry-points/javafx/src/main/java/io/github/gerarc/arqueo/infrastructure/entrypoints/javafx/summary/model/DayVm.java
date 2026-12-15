package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.time.LocalDate;

/** One day: income and the magnitude of the expense (both zero or more). */
public record DayVm(LocalDate date, double income, double expense) {
}
