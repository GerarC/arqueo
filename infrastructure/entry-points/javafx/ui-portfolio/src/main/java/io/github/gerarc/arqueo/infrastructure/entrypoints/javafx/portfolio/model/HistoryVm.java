package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model;

import java.time.LocalDate;

/** The portfolio at the date of one statement. */
public record HistoryVm(LocalDate date, double equity, double funds, double total) {
}
