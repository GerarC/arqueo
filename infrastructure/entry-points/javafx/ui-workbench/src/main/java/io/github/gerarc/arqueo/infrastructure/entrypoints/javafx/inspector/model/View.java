package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showDetail(MovementDetailVm detail);

    void showNotFound();

    void showError(ErrorVm error);
}
