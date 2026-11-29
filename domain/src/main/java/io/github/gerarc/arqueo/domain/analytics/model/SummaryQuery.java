package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import java.util.Currency;

/** A request for the summary of one currency in a range of days. */
public record SummaryQuery(Currency currency, DateRange range) {
}
