package io.github.gerarc.arqueo.domain.analytics.model;

import java.time.YearMonth;

/** The totals of one month. */
public record MonthlyFlow(YearMonth month, FlowTotals totals) {
}
