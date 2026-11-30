package io.github.gerarc.arqueo.domain.profile.api;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;

/** Builds the financial profile of one currency, range and set of accounts. */
public interface GetFinancialProfileServicePort {

    FinancialProfile getFinancialProfile(SummaryQuery query);
}
