package io.github.gerarc.arqueo.domain.planning.api;

import java.util.UUID;

/** Deletes a budget. */
public interface DeleteBudgetServicePort {

    void deleteBudget(UUID budgetId);
}
