package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.model.UndoResult;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Reverts everything one plugin changed through the data layer, off the UI thread. */
public final class UndoPluginChangesPresenter {

    private final UndoActorChangesServicePort service;
    private final Executor background;
    private final Executor ui;

    public UndoPluginChangesPresenter(UndoActorChangesServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void undo(String pluginId, Consumer<UndoResult> onDone, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> service.undoChangesOf(pluginId), onDone,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
