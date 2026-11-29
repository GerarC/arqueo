package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.application.analytics.utils.RecurringCalculator;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

/**
 * Builds the recurring movements of one currency in a range of days and the balance projection. The starting
 * balance is the sum of the closing balances of the latest statement of each savings account of the currency.
 */
public final class GetRecurringReportUseCase implements GetRecurringReportServicePort {

    private final AnalyticsQueryPort queries;
    private final StatementQueryPort statements;

    public GetRecurringReportUseCase(AnalyticsQueryPort queries, StatementQueryPort statements) {
        this.queries = Objects.requireNonNull(queries, "queries");
        this.statements = Objects.requireNonNull(statements, "statements");
    }

    @Override
    public RecurringReport getRecurringReport(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        return RecurringCalculator.calculate(query, queries.findFlowRows(query.currency(), query.range()).stream()
                .filter(row -> query.includes(row.accountId())).toList(), startingBalance(query));
    }

    private Money startingBalance(SummaryQuery query) {
        Map<UUID, StatementOverview> latest = statements.findOverviews().stream()
                .filter(overview -> overview.account().kind() == AccountKind.SAVINGS)
                .filter(overview -> overview.currency().equals(query.currency()))
                .filter(overview -> query.includes(overview.accountId()))
                .collect(Collectors.toMap(StatementOverview::accountId, overview -> overview,
                        BinaryOperator.maxBy(Comparator.comparing((StatementOverview o) -> o.period().to()))));
        List<Money> closings = latest.values().stream().map(overview -> overview.closingBalance().money()).toList();
        return closings.stream().reduce(Money.zero(query.currency()), Money::plus);
    }
}
