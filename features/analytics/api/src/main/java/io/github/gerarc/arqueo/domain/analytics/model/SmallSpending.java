package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.util.List;

/**
 * The purchases up to a limit the user chose.
 *
 * @param count    how many there are
 * @param total    what they add up to (positive)
 * @param spending everything spent in the same range, to tell their share
 * @param groups   by description, the largest total first
 */
public record SmallSpending(int count, Money total, Money spending, List<SmallSpendGroup> groups) {

    public SmallSpending {
        groups = List.copyOf(groups);
    }
}
