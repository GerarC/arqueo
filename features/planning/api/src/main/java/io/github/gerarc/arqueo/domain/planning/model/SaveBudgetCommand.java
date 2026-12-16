package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;
import java.util.UUID;

/** Request to set the monthly cap of a category in a currency: creates the budget or changes the existing one. */
public record SaveBudgetCommand(UUID categoryId, Money monthlyCap) {

    public SaveBudgetCommand {
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(monthlyCap, "monthlyCap");
    }
}
