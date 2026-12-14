package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * A figure in two periods and how it moved.
 *
 * @param current    the figure in the current period
 * @param previous   the figure in the earlier period
 * @param difference current minus previous
 * @param ratio      the difference divided by the absolute previous figure (0.25 is +25 %); empty when the previous
 *                   figure is zero, because a percentage of nothing is not defined
 */
public record MoneyChange(Money current, Money previous, Money difference, Optional<BigDecimal> ratio) {

    public MoneyChange {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(previous, "previous");
        Objects.requireNonNull(difference, "difference");
        Objects.requireNonNull(ratio, "ratio");
    }
}
