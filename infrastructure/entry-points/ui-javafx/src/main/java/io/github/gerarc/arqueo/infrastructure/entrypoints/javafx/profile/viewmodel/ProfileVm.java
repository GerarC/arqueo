package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

/**
 * What the Profile view shows. Amounts are plain doubles of the report currency; the fractions (savings rate, shares,
 * ratios) are 0.1234 for 12.34 %. A {@code null} figure means "not computable" (no income, no balances).
 */
public record ProfileVm(Currency currency, boolean empty, double income, double spent, double net,
        Double savingsRate, double averageSpend, List<CategoryVm> categories, List<CostVm> costs, double totalCosts,
        Double costsShare, List<WorthVm> worth, Double liquid, Double debts, Double netWorth, Double runwayMonths,
        Double debtRatio) {

    /** Spending of one category, with its label already resolved. */
    public record CategoryVm(String label, double amount, double share) {
    }

    /** One kind of financial cost, with its label already resolved. */
    public record CostVm(String label, double amount) {
    }

    /** The position at the end of a month (the date is the last day of that month). */
    public record WorthVm(LocalDate date, double netWorth, double assets, double debts) {
    }
}
