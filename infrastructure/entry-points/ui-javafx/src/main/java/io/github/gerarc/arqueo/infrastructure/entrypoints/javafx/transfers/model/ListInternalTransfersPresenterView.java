package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.InternalTransferVm;

import java.util.List;

/** What the screen must be able to show. */
public interface ListInternalTransfersPresenterView {

    void transfersListed(List<InternalTransferVm> transfers);

    void listFailed(ErrorVm error);
}
