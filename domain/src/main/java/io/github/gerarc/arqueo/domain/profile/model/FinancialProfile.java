package io.github.gerarc.arqueo.domain.profile.model;

import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.domain.profile.utils.constants.FinancialProfileConstants.FRACTION_SCALE;

/**
 * The financial profile of one currency and range. Amounts are in the report currency; the spending is positive.
 *
 * @param totals              income, expense and net of the range (the same figures as the summary)
 * @param savingsRate         net divided by income; empty when there is no income
 * @param averageMonthlySpend spending divided by the months that have flows
 * @param spendingByCategory  spending per category, largest first
 * @param costs               financial costs per type, largest first
 * @param totalCosts          the sum of the costs
 * @param netWorth            one point per month, from the first month with a statement balance
 */
public record FinancialProfile(Currency currency, DateRange range, FlowTotals totals,
        Optional<BigDecimal> savingsRate, Money averageMonthlySpend, List<CategorySpend> spendingByCategory,
        List<CostLine> costs, Money totalCosts, List<NetWorthPoint> netWorth) {

    /** The last point of the net worth, if there is one. */
    public Optional<NetWorthPoint> latest() {
        return netWorth.isEmpty() ? Optional.empty() : Optional.of(netWorth.getLast());
    }

    /** How many months the liquid money would cover at the average spending; empty without spending or balances. */
    public Optional<BigDecimal> runwayMonths() {
        if (averageMonthlySpend.amount().signum() <= 0) {
            return Optional.empty();
        }
        return latest().map(point -> point.liquid().amount()
                .divide(averageMonthlySpend.amount(), 1, RoundingMode.HALF_UP));
    }

    /** Debts divided by assets at the last point; empty when there are no assets. */
    public Optional<BigDecimal> debtRatio() {
        return latest().filter(point -> point.assets().amount().signum() > 0).map(point -> point.debts().amount()
                .divide(point.assets().amount(), FRACTION_SCALE, RoundingMode.HALF_UP));
    }

    /** The costs divided by the income; empty when there is no income. */
    public Optional<BigDecimal> costsShareOfIncome() {
        BigDecimal income = totals.income().amount();
        if (income.signum() <= 0) {
            return Optional.empty();
        }
        return Optional.of(totalCosts.amount().divide(income, FRACTION_SCALE, RoundingMode.HALF_UP));
    }

    /** Whether there is nothing to show: no flows and no balances. */
    public boolean empty() {
        return totals.income().signum() == 0 && totals.expense().signum() == 0 && netWorth.isEmpty();
    }
}
