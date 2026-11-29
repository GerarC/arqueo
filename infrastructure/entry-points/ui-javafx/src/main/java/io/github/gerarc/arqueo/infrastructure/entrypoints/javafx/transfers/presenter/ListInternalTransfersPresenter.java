package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter;

import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper.InternalTransferMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.InternalTransferVm;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.Executor;

/** Lists every internal transfer off the UI thread and reports the rows to its view. */
public final class ListInternalTransfersPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void transfersListed(List<InternalTransferVm> transfers);

        void listFailed(ErrorVm error);
    }

    private final ListInternalTransfersServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private InternalTransferMapper mapper;

    public ListInternalTransfersPresenter(ListInternalTransfersServicePort service, Executor background,
            Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view; call again after the window is rebuilt, for instance on a language change. */
    public void attach(View newView, InternalTransferMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
    }

    public void list() {
        BackgroundCalls.run(background, ui,
                () -> service.listInternalTransfers(OptionalInt.empty()),
                views -> view.transfersListed(mapper.map(views)),
                error -> view.listFailed(ErrorMapper.toErrorVm(error)));
    }
}
