package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.Currency;
import java.util.List;

/** What the budgets tab shows: the budgets of a currency in a month and the categories that can get one. */
public record BudgetsVm(Currency currency, String month, DateRange period, List<BudgetVm> budgets,
        List<CategoryOptionVm> expenseCategories) {
}
