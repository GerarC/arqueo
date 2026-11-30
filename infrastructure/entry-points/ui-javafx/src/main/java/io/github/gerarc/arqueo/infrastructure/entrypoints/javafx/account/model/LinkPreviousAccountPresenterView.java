package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.LinkUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface LinkPreviousAccountPresenterView {

    void linkUpdated(LinkUpdatedVm updated);

    void linkFailed(ErrorVm error);
}
