package io.github.gerarc.arqueo.domain.profile.api;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import java.util.List;

/** The profile of movements the caller has already read, without net worth. */
public interface BuildSpendingProfileServicePort {

    FinancialProfile buildSpendingProfile(SummaryQuery query, List<FlowRow> rows);
}
