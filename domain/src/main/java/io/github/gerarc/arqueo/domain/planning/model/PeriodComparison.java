package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A range compared with an earlier one. Spending and costs are positive figures; internal transfers, card payments
 * and fund movements never count (the same flow rules as the summary and the profile).
 *
 * @param current              the chosen range
 * @param previous             the range it is compared with
 * @param income               income in both periods
 * @param spending             spending in both periods
 * @param net                  income minus spending in both periods
 * @param costs                financial costs in both periods
 * @param currentSavingsRate   net divided by income in the current period; empty without income
 * @param previousSavingsRate  the same in the earlier period
 * @param spendingByCategory   spending per category, the largest absolute change first
 */
public record PeriodComparison(Currency currency, DateRange current, DateRange previous, MoneyChange income,
        MoneyChange spending, MoneyChange net, MoneyChange costs, Optional<BigDecimal> currentSavingsRate,
        Optional<BigDecimal> previousSavingsRate, List<CategoryChange> spendingByCategory) {

    public PeriodComparison {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(previous, "previous");
        Objects.requireNonNull(income, "income");
        Objects.requireNonNull(spending, "spending");
        Objects.requireNonNull(net, "net");
        Objects.requireNonNull(costs, "costs");
        Objects.requireNonNull(currentSavingsRate, "currentSavingsRate");
        Objects.requireNonNull(previousSavingsRate, "previousSavingsRate");
        spendingByCategory = List.copyOf(spendingByCategory);
    }
}
