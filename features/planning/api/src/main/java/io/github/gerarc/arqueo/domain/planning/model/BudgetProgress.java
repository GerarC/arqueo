package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A budget and what was spent against it in the evaluated month.
 *
 * @param budget the budget
 * @param spent  the spending of its category in the month (zero or positive)
 * @param share  spent divided by the cap (0.8000 is 80 %), can be above one
 * @param status where the share falls
 */
public record BudgetProgress(Budget budget, Money spent, BigDecimal share, BudgetStatus status) {

    public BudgetProgress {
        Objects.requireNonNull(budget, "budget");
        Objects.requireNonNull(spent, "spent");
        Objects.requireNonNull(share, "share");
        Objects.requireNonNull(status, "status");
    }
}
