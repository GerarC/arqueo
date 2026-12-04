package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.UUID;

/** What the screen must be able to show. */
public interface RemoveInternalTransferPresenterView {

    void transferRemoved(UUID matchId);

    void removeFailed(ErrorVm error);
}
