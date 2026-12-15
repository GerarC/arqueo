package io.github.gerarc.arqueo.domain.planning.spi;

import io.github.gerarc.arqueo.domain.planning.model.Budget;

import java.util.Currency;
import java.util.List;

/** Pure reads of budgets. */
public interface BudgetQueryPort {

    /** The live budgets in the currency. */
    List<Budget> findAll(Currency currency);
}
