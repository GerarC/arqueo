package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter;

import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.DetectionVm;
import java.util.Objects;
import java.util.concurrent.Executor;

/** Runs the internal-transfer detection off the UI thread and reports the outcome to its view. */
public final class DetectInternalTransfersPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void detected(DetectionVm detection);

        void detectionFailed(ErrorVm error);
    }

    private final DetectInternalTransfersServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;

    public DetectInternalTransfersPresenter(DetectInternalTransfersServicePort service, Executor background,
            Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view; call again after the window is rebuilt, for instance on a language change. */
    public void attach(View newView) {
        this.view = Objects.requireNonNull(newView, "view");
    }

    public void detect() {
        BackgroundCalls.run(background, ui,
                service::detectInternalTransfers,
                result -> view.detected(new DetectionVm(result.created(), result.active())),
                error -> view.detectionFailed(ErrorMapper.toErrorVm(error)));
    }
}
