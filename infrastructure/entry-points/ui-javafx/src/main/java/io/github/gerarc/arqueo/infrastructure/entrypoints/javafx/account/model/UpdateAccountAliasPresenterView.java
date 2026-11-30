package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AliasUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface UpdateAccountAliasPresenterView {

    void aliasUpdated(AliasUpdatedVm updated);

    void aliasFailed(ErrorVm error);
}
