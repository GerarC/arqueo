package io.github.gerarc.arqueo.domain.planning.api;

import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparisonQuery;

/** Compares a range with an earlier period: income, spending, savings rate, costs and spending per category. */
public interface GetPeriodComparisonServicePort {

    PeriodComparison getPeriodComparison(PeriodComparisonQuery query);
}
