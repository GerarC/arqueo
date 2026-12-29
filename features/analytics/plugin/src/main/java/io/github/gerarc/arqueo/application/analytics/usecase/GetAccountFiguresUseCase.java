package io.github.gerarc.arqueo.application.analytics.usecase;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.GetStatementsServicePort;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.analytics.api.GetAccountFiguresServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.AccountFigures;
import io.github.gerarc.arqueo.domain.analytics.model.AccountRate;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** See {@link GetAccountFiguresServicePort}. */
public final class GetAccountFiguresUseCase implements GetAccountFiguresServicePort {

    private final FindStatementOverviewsServicePort overviews;
    private final GetStatementsServicePort statementsByHash;

    public GetAccountFiguresUseCase(FindStatementOverviewsServicePort overviews,
            GetStatementsServicePort statementsByHash) {
        this.overviews = Objects.requireNonNull(overviews, "overviews");
        this.statementsByHash = Objects.requireNonNull(statementsByHash, "statementsByHash");
    }

    @Override
    public Optional<AccountFigures> getAccountFigures(UUID accountId, int year) {
        Objects.requireNonNull(accountId, "accountId");
        return overviews.findStatementOverviews().stream()
                .filter(overview -> overview.accountId().equals(accountId) && (year == ALL_YEARS || overview.period().to().getYear() == year))
                .sorted(Comparator.comparing((StatementOverview o) -> o.period().to()).reversed())
                .flatMap(overview -> statementsByHash.getStatements(overview.sha256()).stream()
                        .filter(AccountStatement.class::isInstance).map(AccountStatement.class::cast)
                        .filter(statement -> statement.account().id().equals(accountId)
                                && statement.period().equals(overview.period())))
                .map(GetAccountFiguresUseCase::figures)
                .filter(figures -> figures.averageBalance().isPresent() || !figures.rates().isEmpty())
                .findFirst();
    }

    private static AccountFigures figures(AccountStatement statement) {
        List<AccountRate> rates = statement.terms().stream()
                .filter(term -> term.kind() == TermKind.ACCOUNT_RATE)
                .map(term -> new AccountRate(term.detail(), new BigDecimal(term.value())))
                .toList();
        return new AccountFigures(statement.period().to(), statement.facts().stream()
                .filter(fact -> fact.kind() == FactKind.AVERAGE_BALANCE)
                .map(fact -> fact.value().money()).findFirst(), rates);
    }
}
