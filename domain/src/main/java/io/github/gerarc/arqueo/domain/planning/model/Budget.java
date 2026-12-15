package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;
import java.util.UUID;

/**
 * A monthly spending cap for one expense category in one currency. There is at most one per category and currency.
 *
 * @param id         stable identifier
 * @param categoryId the category the cap applies to
 * @param monthlyCap the most to spend in a month (positive); its currency is the currency of the budget
 */
public record Budget(UUID id, UUID categoryId, Money monthlyCap) {

    public Budget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(monthlyCap, "monthlyCap");
    }
}
