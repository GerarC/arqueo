package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.planning.model.CategoryChange;
import io.github.gerarc.arqueo.domain.planning.model.MoneyChange;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.profile.model.CategorySpend;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.planning.utils.constants.PeriodComparisonConstants.RATIO_SCALE;

/** Compares the financial profiles of two periods of the same currency. Pure. */
public final class PeriodComparisonCalculator {

    private PeriodComparisonCalculator() {
    }

    public static PeriodComparison compare(FinancialProfile current, FinancialProfile previous) {
        return new PeriodComparison(current.currency(), current.range(), previous.range(),
                change(current.totals().income(), previous.totals().income()),
                change(current.totals().expense().negate(), previous.totals().expense().negate()),
                change(current.totals().net(), previous.totals().net()),
                change(current.totalCosts(), previous.totalCosts()),
                current.savingsRate(), previous.savingsRate(),
                byCategory(current, previous));
    }

    /** The difference and, when the earlier figure is not zero, the difference relative to its absolute value. */
    static MoneyChange change(Money current, Money previous) {
        Money difference = current.minus(previous);
        Optional<BigDecimal> ratio = previous.amount().signum() == 0 ? Optional.empty()
                : Optional.of(difference.amount().divide(previous.amount().abs(), RATIO_SCALE,
                        RoundingMode.HALF_UP));
        return new MoneyChange(current, previous, difference, ratio);
    }

    private static List<CategoryChange> byCategory(FinancialProfile current, FinancialProfile previous) {
        Money zero = Money.zero(current.currency());
        Map<Optional<UUID>, Money> now = amounts(current.spendingByCategory());
        Map<Optional<UUID>, Money> before = amounts(previous.spendingByCategory());
        Set<Optional<UUID>> categories = new LinkedHashSet<>(now.keySet());
        categories.addAll(before.keySet());
        List<CategoryChange> changes = new ArrayList<>();
        for (Optional<UUID> category : categories) {
            changes.add(new CategoryChange(category,
                    change(now.getOrDefault(category, zero), before.getOrDefault(category, zero))));
        }
        changes.sort(Comparator.comparing((CategoryChange c) -> c.spending().difference().amount().abs())
                .reversed());
        return changes;
    }

    private static Map<Optional<UUID>, Money> amounts(List<CategorySpend> spending) {
        Map<Optional<UUID>, Money> amounts = new LinkedHashMap<>();
        spending.forEach(line -> amounts.merge(line.categoryId(), line.amount(), Money::plus));
        return amounts;
    }
}
