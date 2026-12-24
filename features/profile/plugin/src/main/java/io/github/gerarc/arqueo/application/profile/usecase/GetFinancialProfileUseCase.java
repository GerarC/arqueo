package io.github.gerarc.arqueo.application.profile.usecase;

import io.github.gerarc.arqueo.domain.profile.utils.ProfileCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;

import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

/** Builds the financial profile of one currency and range from the live movements and the statement balances. */
public final class GetFinancialProfileUseCase implements GetFinancialProfileServicePort {

    private final AnalyticsQueryPort analytics;
    private final StatementQueryPort statements;
    private final ClockPort clock;

    public GetFinancialProfileUseCase(AnalyticsQueryPort analytics, StatementQueryPort statements, ClockPort clock) {
        this.analytics = Objects.requireNonNull(analytics, "analytics");
        this.statements = Objects.requireNonNull(statements, "statements");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public FinancialProfile getFinancialProfile(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        return ProfileCalculator.calculate(query,
                analytics.findFlowRows(query.currency(), query.range()).stream()
                        .filter(row -> query.includes(row.accountId())).toList(),
                statements.findOverviews(), LocalDate.ofInstant(clock.now(), ZoneId.systemDefault()));
    }
}
