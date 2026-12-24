package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.portfolio.model.FundReturn;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;

import java.time.LocalDate;
import java.util.*;

/** Works out the units, the unit value and the yield of a fund from its statements. */
final class FundReturns {

    private FundReturns() {
    }

    /**
     * The return of the fund of this statement, adding up the statements of the same account up to its end date: the
     * capital is the opening balance of the first one plus the deposits minus the withdrawals, and the gain is the net
     * yield.
     */
    static FundReturn of(FundStatement latest, List<FundStatement> all) {
        UUID account = latest.account().id();
        // One statement per period, oldest first, up to the end of the latest one.
        NavigableMap<LocalDate, FundStatement> byStart = new TreeMap<>();
        for (FundStatement statement : all) {
            if (statement.account().id().equals(account)
                    && !statement.period().to().isAfter(latest.period().to())) {
                byStart.put(statement.period().from(), statement);
            }
        }
        byStart.putIfAbsent(latest.period().from(), latest);

        Collection<FundStatement> history = byStart.values();
        Money opening = byStart.firstEntry().getValue().openingBalance().money();
        Money zero = Money.zero(opening.currency());

        Money contributions = history.stream()
                .map(FundReturns::netContribution)
                .reduce(zero, Money::plus);
        Money capital = opening.plus(contributions);

        Money gain = history.stream()
                .flatMap(statement -> statement.facts().stream())
                .filter(fact -> fact.kind() == FactKind.INVESTMENT_RETURN)
                .map(fact -> fact.value().money())
                .reduce(zero, Money::plus);

        return new FundReturn(
                latest.closingUnits().value(),
                latest.unitValue().value(),
                capital,
                gain,
                capital.signum() > 0
                        ? PortfolioCalculator.percent(gain.amount(), capital.amount())
                        : Optional.empty());
    }

    private static Money netContribution(FundStatement statement) {
        return statement.figures().get(FundFigure.ADDITIONS).money()
                .minus(statement.figures().get(FundFigure.WITHDRAWALS).money());
    }
}
