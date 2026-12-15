package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showYearOverview(YearOverviewVm overview);

    void showError(ErrorVm error);
}
