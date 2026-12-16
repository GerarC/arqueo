package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Lists what one plugin changed, off the UI thread. */
public final class ListPluginChangesPresenter {

    private final ListChangesServicePort service;
    private final Executor background;
    private final Executor ui;

    public ListPluginChangesPresenter(ListChangesServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void load(String pluginId, Consumer<List<ChangeRecord>> onLoaded, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> service.listChangesOf(pluginId), onLoaded,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
