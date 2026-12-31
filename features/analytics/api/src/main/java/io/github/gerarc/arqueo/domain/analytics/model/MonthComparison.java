package io.github.gerarc.arqueo.domain.analytics.model;

/** Two complete months that can be compared: the later one and the one before it. */
public record MonthComparison(MonthlyFlow previous, MonthlyFlow last) {
}
