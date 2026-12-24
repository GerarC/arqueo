package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.GetStatementsServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.application.analytics.utils.CardReportCalculator;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

public final class GetCardReportUseCase implements GetCardReportServicePort {

    private final FindStatementOverviewsServicePort overviews;
    private final GetStatementsServicePort statementsByHash;

    public GetCardReportUseCase(FindStatementOverviewsServicePort overviews, GetStatementsServicePort statementsByHash) {
        this.overviews = Objects.requireNonNull(overviews, "overviews");
        this.statementsByHash = Objects.requireNonNull(statementsByHash, "statementsByHash");
    }

    @Override
    public List<CardSnapshot> getCardReport(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        Map<UUID, StatementOverview> latest = overviews.findStatementOverviews().stream()
                .filter(overview -> overview.account().kind() == AccountKind.CREDIT_CARD)
                .filter(overview -> overview.currency().equals(query.currency()))
                .filter(overview -> query.includes(overview.accountId()))
                .filter(overview -> query.range().contains(overview.period().to()))
                .collect(Collectors.toMap(overview -> overview.accountId(),
                        overview -> overview,
                        BinaryOperator.maxBy(Comparator.comparing((StatementOverview o) -> o.period().to()))));
        return latest.values().stream().flatMap(overview -> statementsByHash.getStatements(overview.sha256()).stream()
                        .filter(CardStatement.class::isInstance).map(CardStatement.class::cast)
                        .filter(statement -> statement.account().id().equals(overview.accountId()))
                        .filter(statement -> statement.closingBalance().money().currency()
                                .equals(overview.currency()))
                        .map(CardReportCalculator::snapshot))
                .sorted(Comparator.comparing(CardSnapshot::cut).reversed()
                        .thenComparing(snapshot -> snapshot.account().last4()))
                .toList();
    }
}
