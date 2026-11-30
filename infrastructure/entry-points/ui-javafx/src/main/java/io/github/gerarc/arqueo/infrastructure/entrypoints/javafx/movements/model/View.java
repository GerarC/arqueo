package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showMovements(MovementsVm movements);

    void showError(ErrorVm error);
}
