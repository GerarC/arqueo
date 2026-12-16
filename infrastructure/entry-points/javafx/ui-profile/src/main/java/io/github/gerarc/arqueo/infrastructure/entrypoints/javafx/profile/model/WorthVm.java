package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model;

import java.time.LocalDate;

/** The position at the end of a month (the date is the last day of that month). */
public record WorthVm(LocalDate date, double netWorth, double assets, double debts) {
}
