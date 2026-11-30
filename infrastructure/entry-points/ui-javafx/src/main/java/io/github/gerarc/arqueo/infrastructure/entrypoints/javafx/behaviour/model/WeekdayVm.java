package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model;

/** One day of the week: its name, what was spent and how many expenses. */
public record WeekdayVm(String label, double spent, int count) {
}
