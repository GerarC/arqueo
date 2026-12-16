package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    /** One chart per currency of the account; never empty (one chart means a single-currency account). */
    void showBalances(List<BalanceVm> balances);

    void showError(ErrorVm error);
}
