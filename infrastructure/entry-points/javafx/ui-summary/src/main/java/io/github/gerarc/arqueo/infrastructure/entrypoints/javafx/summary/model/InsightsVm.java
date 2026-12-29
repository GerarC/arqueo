package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

/** Figures derived from the totals; null when they cannot be worked out. */
public record InsightsVm(Double savingsRatePercent, MonthChangeVm change) {
}
