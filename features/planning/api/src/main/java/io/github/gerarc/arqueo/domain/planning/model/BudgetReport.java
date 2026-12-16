package io.github.gerarc.arqueo.domain.planning.model;

import java.time.YearMonth;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * The budgets of one currency evaluated on the latest month of the requested range (that month up to the end of the
 * range), most used first.
 */
public record BudgetReport(Currency currency, YearMonth month, List<BudgetProgress> budgets) {

    public BudgetReport {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(month, "month");
        budgets = List.copyOf(budgets);
    }
}
