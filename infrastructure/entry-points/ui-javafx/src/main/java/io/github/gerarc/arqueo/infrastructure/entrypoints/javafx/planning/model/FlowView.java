package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.FlowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the flow tab must be able to show. */
public interface FlowView {

    void showLoading();

    void showNoCurrency();

    void showFlow(FlowVm flow);

    void showError(ErrorVm error);
}
