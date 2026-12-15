package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.application.planning.utils.PeriodComparisonCalculator;
import io.github.gerarc.arqueo.application.planning.utils.PreviousRange;
import io.github.gerarc.arqueo.application.profile.utils.ProfileCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparisonQuery;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;

import java.util.List;
import java.util.Objects;

/** Compares the chosen range with an earlier one, using the same flow rules as the summary and the profile. */
public final class GetPeriodComparisonUseCase implements GetPeriodComparisonServicePort {

    private final AnalyticsQueryPort analytics;

    public GetPeriodComparisonUseCase(AnalyticsQueryPort analytics) {
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public PeriodComparison getPeriodComparison(PeriodComparisonQuery request) {
        Objects.requireNonNull(request, "request");
        SummaryQuery current = request.query();
        DateRange earlier = PreviousRange.of(current.range(), request.mode());
        return PeriodComparisonCalculator.compare(profile(current), profile(
                new SummaryQuery(current.currency(), earlier, current.accounts())));
    }

    /** The net worth is not needed here, so no statement overviews are given. */
    private FinancialProfile profile(SummaryQuery query) {
        return ProfileCalculator.calculate(query,
                analytics.findFlowRows(query.currency(), query.range()).stream()
                        .filter(row -> query.includes(row.accountId())).toList(),
                List.of());
    }
}
