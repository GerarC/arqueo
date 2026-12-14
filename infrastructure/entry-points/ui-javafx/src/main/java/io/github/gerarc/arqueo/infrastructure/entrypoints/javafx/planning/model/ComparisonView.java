package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.ComparisonVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the comparison tab must be able to show. */
public interface ComparisonView {

    void showLoading();

    void showNoCurrency();

    void showComparison(ComparisonVm comparison);

    void showError(ErrorVm error);
}
