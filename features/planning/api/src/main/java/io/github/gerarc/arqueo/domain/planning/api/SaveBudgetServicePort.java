package io.github.gerarc.arqueo.domain.planning.api;

import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;

/** Sets the monthly cap of an expense category in a currency (one budget per category and currency). */
public interface SaveBudgetServicePort {

    Budget saveBudget(SaveBudgetCommand command);
}
