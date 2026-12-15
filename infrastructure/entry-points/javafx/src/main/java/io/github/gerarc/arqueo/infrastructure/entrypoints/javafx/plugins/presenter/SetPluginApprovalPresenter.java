package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Approves or revokes one plugin file off the UI thread. */
public final class SetPluginApprovalPresenter {

    private final SetPluginApprovalServicePort service;
    private final Executor background;
    private final Executor ui;

    public SetPluginApprovalPresenter(SetPluginApprovalServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void set(String sha256, boolean approved, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            service.setPluginApproval(sha256, approved);
            return sha256;
        }, done -> onSuccess.run(), error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
