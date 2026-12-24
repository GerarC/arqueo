package io.github.gerarc.arqueo.application.profile.usecase;

import java.util.List;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.api.SummarizeFlowsServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.profile.utils.ProfileCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;

import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

/** Builds the financial profile of one currency and range from the live movements and the statement balances. */
public final class GetFinancialProfileUseCase implements GetFinancialProfileServicePort {

    private final SummarizeFlowsServicePort summaries;
    private final ListFlowRowsServicePort analytics;
    private final FindStatementOverviewsServicePort statements;
    private final ClockPort clock;

    public GetFinancialProfileUseCase(SummarizeFlowsServicePort summaries, ListFlowRowsServicePort analytics, FindStatementOverviewsServicePort statements, ClockPort clock) {
        this.summaries = Objects.requireNonNull(summaries, "summaries");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
        this.statements = Objects.requireNonNull(statements, "statements");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public FinancialProfile getFinancialProfile(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        List<FlowRow> rows = analytics.listFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList();
        return ProfileCalculator.calculate(query, summaries.summarizeFlows(query, rows), rows,
                statements.findStatementOverviews(), LocalDate.ofInstant(clock.now(), ZoneId.systemDefault()));
    }
}
