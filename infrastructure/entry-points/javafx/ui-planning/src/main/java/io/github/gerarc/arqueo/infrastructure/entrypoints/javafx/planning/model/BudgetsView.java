package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.BudgetsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the budgets tab must be able to show. */
public interface BudgetsView {

    void showLoading();

    void showNoCurrency();

    void showBudgets(BudgetsVm budgets);

    void showError(ErrorVm error);
}
