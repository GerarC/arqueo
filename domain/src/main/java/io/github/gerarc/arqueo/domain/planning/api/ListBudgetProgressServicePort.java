package io.github.gerarc.arqueo.domain.planning.api;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.planning.model.BudgetReport;

/** Evaluates the budgets of the currency on the latest month of the range, for the accounts asked. */
public interface ListBudgetProgressServicePort {

    BudgetReport listBudgetProgress(SummaryQuery query);
}
