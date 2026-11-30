package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

/**
 * Figures derived from the totals, in percent; null when they cannot be worked out (no income, or fewer than two
 * months to compare).
 */
public record InsightsVm(Double savingsRatePercent, Double incomeChangePercent, Double expenseChangePercent,
        Double netChangePercent) {
}
