package io.github.gerarc.arqueo.domain.planning.spi;

import io.github.gerarc.arqueo.domain.planning.model.Budget;

import java.time.Instant;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/** Writes of budgets, and the read that decides whether a save creates or changes one. */
public interface BudgetCommandPort {

    /** The live budget of the category in the currency, if there is one. */
    Optional<Budget> findByCategory(UUID categoryId, Currency currency);

    void insert(Budget budget, Instant at);

    /** Changes the cap of an existing budget, version + 1. */
    void update(Budget budget, Instant at);

    /** Soft-deletes the budget; false when it does not exist. */
    boolean delete(UUID budgetId, Instant at);
}
