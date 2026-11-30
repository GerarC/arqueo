package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showNoCurrency();

    void showBehaviour(BehaviourVm behaviour);

    void showError(ErrorVm error);
}
