package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.application.analytics.utils.BehaviourCalculator;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;

import java.util.Objects;

/** Builds the behaviour report of one currency in a range of days from the live movements. */
public final class GetBehaviourReportUseCase implements GetBehaviourReportServicePort {

    private final AnalyticsQueryPort queries;

    public GetBehaviourReportUseCase(AnalyticsQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public BehaviourReport getBehaviourReport(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        return BehaviourCalculator.calculate(query, queries.findFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList());
    }
}
