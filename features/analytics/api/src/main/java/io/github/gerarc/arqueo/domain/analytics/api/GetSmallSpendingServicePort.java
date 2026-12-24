package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.SmallSpending;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.Money;

/** The small purchases of a range: those up to a limit of the same currency. */
public interface GetSmallSpendingServicePort {

    SmallSpending getSmallSpending(SummaryQuery query, Money limit);
}
