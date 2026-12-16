package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showNoCurrency();

    void showSummary(SummaryVm summary);

    void showError(ErrorVm error);
}
