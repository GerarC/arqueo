package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.application.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.planning.model.BudgetStatus;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.planning.utils.constants.BudgetCalculatorConstants.ALERT_FROM;
import static io.github.gerarc.arqueo.application.planning.utils.constants.BudgetCalculatorConstants.SHARE_SCALE;

/** Evaluates budgets against the spending of a month. Pure. */
public final class BudgetCalculator {

    private BudgetCalculator() {
    }

    /**
     * The progress of every budget, most used first. Only expense rows of the budget's category count (internal
     * transfers, card payments and fund movements never do); rows without a category belong to no budget.
     */
    public static List<BudgetProgress> progress(List<Budget> budgets, List<FlowRow> monthRows) {
        Map<UUID, BigDecimal> spentByCategory = new HashMap<>();
        for (FlowRow row : monthRows) {
            if (FlowClassifier.classify(row) == FlowKind.EXPENSE && row.categoryId().isPresent()) {
                spentByCategory.merge(row.categoryId().get(), row.amount().amount().negate(), BigDecimal::add);
            }
        }
        return budgets.stream()
                .map(budget -> evaluate(budget, spentByCategory.getOrDefault(budget.categoryId(), BigDecimal.ZERO)))
                .sorted(Comparator.comparing(BudgetProgress::share).reversed())
                .toList();
    }

    static BudgetProgress evaluate(Budget budget, BigDecimal spent) {
        BigDecimal share = spent.divide(budget.monthlyCap().amount(), SHARE_SCALE, RoundingMode.HALF_UP);
        BudgetStatus status = spent.compareTo(budget.monthlyCap().amount()) > 0 ? BudgetStatus.EXCEEDED
                : share.compareTo(ALERT_FROM) >= 0 ? BudgetStatus.ALERT : BudgetStatus.OK;
        return new BudgetProgress(budget, new Money(spent, budget.monthlyCap().currency()), share, status);
    }
}
