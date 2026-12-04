package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.application.analytics.utils.SummaryCalculator;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;

import java.util.Objects;

/** Builds the summary of one currency in a range of days from the live movements. */
public final class GetSummaryReportUseCase implements GetSummaryReportServicePort {

    private final AnalyticsQueryPort queries;

    public GetSummaryReportUseCase(AnalyticsQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public SummaryReport getSummaryReport(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        return SummaryCalculator.calculate(query, queries.findFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList());
    }
}
