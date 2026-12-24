package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.GetStatementsServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetBankCostReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.BankCostRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.application.analytics.utils.BankCostCalculator;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.List;
import java.util.Objects;

public final class GetBankCostReportUseCase implements GetBankCostReportServicePort {

    private final AnalyticsQueryPort queries;
    private final FindStatementOverviewsServicePort overviews;
    private final GetStatementsServicePort statementsByHash;

    public GetBankCostReportUseCase(AnalyticsQueryPort queries, FindStatementOverviewsServicePort overviews, GetStatementsServicePort statementsByHash) {
        this.queries = Objects.requireNonNull(queries, "queries");
        this.overviews = Objects.requireNonNull(overviews, "overviews");
        this.statementsByHash = Objects.requireNonNull(statementsByHash, "statementsByHash");
    }

    @Override
    public List<BankCostRow> getBankCostReport(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        List<StatementOverview> wanted = overviews.findStatementOverviews().stream()
                .filter(overview -> overview.currency().equals(query.currency()))
                .filter(overview -> query.includes(overview.accountId()))
                .filter(overview -> query.range().contains(overview.period().to()))
                .toList();
        // A document may hold several statements (both currencies of a card): each is read once.
        List<Statement> read = wanted.stream().map(StatementOverview::sha256).distinct()
                .flatMap(sha -> statementsByHash.getStatements(sha).stream())
                .filter(statement -> wanted.stream().anyMatch(overview -> overview.accountId()
                        .equals(statement.account().id()) && overview.period().equals(statement.period())))
                .filter(statement -> statement.closingBalance().money().currency().equals(query.currency()))
                .toList();
        return BankCostCalculator.calculate(read, queries.findFlowRows(query.currency(), query.range()),
                query.currency());
    }
}
