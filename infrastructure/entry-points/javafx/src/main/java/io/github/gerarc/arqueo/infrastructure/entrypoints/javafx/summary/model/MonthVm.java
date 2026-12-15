package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

/** One month: its label and its income, expense (negative) and net. */
public record MonthVm(java.time.YearMonth month, String label, double income, double expense, double net) {
}
