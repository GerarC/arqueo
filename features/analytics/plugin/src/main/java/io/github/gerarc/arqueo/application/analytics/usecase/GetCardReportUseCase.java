package io.github.gerarc.arqueo.application.analytics.usecase;

import java.util.stream.Stream;
import java.util.function.Function;
import java.util.HashMap;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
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
        List<StatementOverview> cards = overviews.findStatementOverviews().stream()
                .filter(overview -> overview.account().kind() == AccountKind.CREDIT_CARD)
                .filter(overview -> overview.currency().equals(query.currency()))
                .filter(overview -> query.includes(overview.accountId()))
                .toList();
        Map<UUID, StatementOverview> latest = cards.stream()
                .filter(overview -> query.range().contains(overview.period().to()))
                .collect(Collectors.toMap(StatementOverview::accountId, overview -> overview,
                        BinaryOperator.maxBy(Comparator.comparing((StatementOverview o) -> o.period().to()))));
        // A document may hold both currencies of several cuts: each is read once.
        Map<String, List<Statement>> read = new HashMap<>();
        Function<StatementOverview, Stream<CardStatement>> statementsOf = overview -> read
                .computeIfAbsent(overview.sha256(), statementsByHash::getStatements).stream()
                .filter(CardStatement.class::isInstance).map(CardStatement.class::cast)
                .filter(statement -> statement.account().id().equals(overview.accountId()))
                .filter(statement -> statement.currency().equals(overview.currency()))
                .filter(statement -> statement.period().equals(overview.period()));
        return latest.values().stream()
                .flatMap(newest -> {
                    List<CardStatement> ledger = cards.stream()
                            .filter(overview -> overview.accountId().equals(newest.accountId()))
                            .filter(overview -> !overview.period().to().isAfter(newest.period().to()))
                            .flatMap(statementsOf).toList();
                    return statementsOf.apply(newest)
                            .map(statement -> CardReportCalculator.snapshot(statement, ledger));
                })
                .sorted(Comparator.comparing(CardSnapshot::cut).reversed()
                        .thenComparing(snapshot -> snapshot.account().last4()))
                .toList();
    }
}
