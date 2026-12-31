package io.github.gerarc.arqueo.application.planning.usecase;

import java.util.Comparator;
import io.github.gerarc.arqueo.domain.profile.api.BuildSpendingProfileServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.application.planning.utils.SpendingDriverCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.application.planning.utils.PeriodComparisonCalculator;
import io.github.gerarc.arqueo.application.planning.utils.PreviousRange;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparisonQuery;

import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.planning.utils.constants.PeriodComparisonConstants.QUIET_DAYS;

/** Compares the chosen range with an earlier one, using the same flow rules as the summary and the profile. */
public final class GetPeriodComparisonUseCase implements GetPeriodComparisonServicePort {

    private final BuildSpendingProfileServicePort profiles;
    private final ListFlowRowsServicePort analytics;

    public GetPeriodComparisonUseCase(BuildSpendingProfileServicePort profiles, ListFlowRowsServicePort analytics) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public PeriodComparison getPeriodComparison(PeriodComparisonQuery request) {
        Objects.requireNonNull(request, "request");
        SummaryQuery asked = request.query();
        SummaryQuery current = new SummaryQuery(asked.currency(), reached(asked), asked.accounts());
        DateRange earlier = PreviousRange.of(current.range(), request.mode());
        SummaryQuery before = new SummaryQuery(current.currency(), earlier, current.accounts());
        List<FlowRow> rows = rows(current);
        List<FlowRow> earlierRows = rows(before);
        PeriodComparison comparison = PeriodComparisonCalculator.compare(
                profiles.buildSpendingProfile(current, rows),
                profiles.buildSpendingProfile(before, earlierRows));
        return new PeriodComparison(comparison.currency(), comparison.current(), comparison.previous(),
                comparison.income(), comparison.spending(), comparison.net(), comparison.costs(),
                comparison.currentSavingsRate(), comparison.previousSavingsRate(),
                SpendingDriverCalculator.explain(comparison.spendingByCategory(), rows, earlierRows));
    }

    /**
     * The period cut where the data ends: a year asked for in full but imported up to March is compared with the
     * same months before, not with a whole year. A few quiet days at the end are not a cut.
     */
    private DateRange reached(SummaryQuery query) {
        DateRange range = query.range();
        return rows(query).stream().map(FlowRow::date).max(Comparator.naturalOrder())
                .filter(last -> last.isBefore(range.to().minusDays(QUIET_DAYS)))
                .map(last -> new DateRange(range.from(), last))
                .orElse(range);
    }

    /** The net worth is not needed here, so no statement overviews are given. */
    private List<FlowRow> rows(SummaryQuery query) {
        return analytics.listFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList();
    }
}
