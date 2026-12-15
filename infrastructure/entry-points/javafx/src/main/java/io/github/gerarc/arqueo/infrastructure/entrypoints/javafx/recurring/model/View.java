package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showNoCurrency();

    void showRecurring(RecurringVm recurring);

    void showError(ErrorVm error);
}
