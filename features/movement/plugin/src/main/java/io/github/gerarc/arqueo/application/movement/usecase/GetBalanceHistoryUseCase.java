package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import java.util.Objects;
import io.github.gerarc.arqueo.application.movement.utils.BalanceHistoryCalculator;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Rebuilds how the balance of an account moved from its statements: the figures and the lines. Every currency of
 * the account is a ledger of its own, so the answer has one history per currency.
 */
public final class GetBalanceHistoryUseCase implements GetBalanceHistoryServicePort {

    private final MovementQueryPort movements;
    private final FindStatementOverviewsServicePort statements;

    public GetBalanceHistoryUseCase(MovementQueryPort movements, FindStatementOverviewsServicePort statements) {
        this.movements = movements;
        this.statements = Objects.requireNonNull(statements, "statements");
    }

    @Override
    public List<BalanceHistory> getBalanceHistory(UUID accountId, DateRange range) {
        List<StatementOverview> overviews = statements.findStatementOverviews();
        List<Currency> currencies = overviews.stream()
                .filter(s -> s.accountId().equals(accountId))
                .filter(s -> overlaps(s.period(), range))
                .map(StatementOverview::currency)
                .distinct()
                .sorted(java.util.Comparator.comparing(Currency::getCurrencyCode))
                .toList();
        if (currencies.isEmpty()) {
            return List.of();
        }
        List<StatementLine> lines = movements.findLines(Optional.of(accountId), range);
        return currencies.stream()
                .map(currency -> BalanceHistoryCalculator.calculate(accountId, currency, range, overviews, lines))
                .toList();
    }

    private static boolean overlaps(StatementPeriod period, DateRange range) {
        return !period.from().isAfter(range.to()) && !period.to().isBefore(range.from());
    }
}
