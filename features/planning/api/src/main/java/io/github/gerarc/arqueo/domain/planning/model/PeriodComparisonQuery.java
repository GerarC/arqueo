package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;

import java.util.Objects;

/**
 * A request to compare a range with an earlier one.
 *
 * @param query the currency, range and accounts to look at (this is the "current" side)
 * @param mode  which earlier period to compare with
 */
public record PeriodComparisonQuery(SummaryQuery query, ComparisonMode mode) {

    public PeriodComparisonQuery {
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(mode, "mode");
    }
}
