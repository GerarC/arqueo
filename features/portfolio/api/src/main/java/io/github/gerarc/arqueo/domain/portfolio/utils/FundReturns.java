package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.portfolio.model.FundReturn;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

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
        Map<LocalDate, FundStatement> own = new TreeMap<>();
        all.stream().filter(f -> f.account().id().equals(account) && !f.period().to().isAfter(latest.period().to()))
                .forEach(f -> own.put(f.period().from(), f));

        Money capital = own.values().iterator().next().openingBalance().money();
        Money gain = Money.zero(capital.currency());
        for (FundStatement statement : own.values()) {
            capital = capital.plus(statement.figures().get(FundFigure.ADDITIONS).money())
                    .minus(statement.figures().get(FundFigure.WITHDRAWALS).money());
            for (Fact fact : statement.facts()) {
                if (fact.kind() == FactKind.INVESTMENT_RETURN) {
                    gain = gain.plus(fact.value().money());
                }
            }
        }
        return new FundReturn(latest.closingUnits().value(), latest.unitValue().value(), capital, gain,
                capital.signum() > 0 ? PortfolioCalculator.percent(gain.amount(), capital.amount())
                        : java.util.Optional.empty());
    }
}
