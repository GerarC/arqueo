package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    /** There is no brokerage statement yet. */
    void showEmpty();

    void showPortfolio(PortfolioVm portfolio);

    void showError(ErrorVm error);
}
