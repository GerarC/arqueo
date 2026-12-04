package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.CostVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.WorthVm;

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
}
