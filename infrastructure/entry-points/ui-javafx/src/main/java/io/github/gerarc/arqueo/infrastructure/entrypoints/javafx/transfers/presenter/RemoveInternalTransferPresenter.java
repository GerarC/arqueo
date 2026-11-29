package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter;

import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Removes one detected transfer off the UI thread and reports the outcome to its view. */
public final class RemoveInternalTransferPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void transferRemoved(UUID matchId);

        void removeFailed(ErrorVm error);
    }

    private final RemoveInternalTransferServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;

    public RemoveInternalTransferPresenter(RemoveInternalTransferServicePort service, Executor background,
            Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view; call again after the window is rebuilt, for instance on a language change. */
    public void attach(View newView) {
        this.view = Objects.requireNonNull(newView, "view");
    }

    public void remove(UUID matchId) {
        BackgroundCalls.run(background, ui,
                () -> {
                    service.removeInternalTransfer(matchId);
                    return matchId;
                },
                id -> view.transferRemoved(id),
                error -> view.removeFailed(ErrorMapper.toErrorVm(error)));
    }
}
