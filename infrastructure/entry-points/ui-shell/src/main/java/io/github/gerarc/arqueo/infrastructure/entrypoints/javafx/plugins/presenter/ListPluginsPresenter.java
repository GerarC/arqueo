package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Lists the plugins off the UI thread. */
public final class ListPluginsPresenter {

    private final ListPluginsServicePort service;
    private final Executor background;
    private final Executor ui;

    public ListPluginsPresenter(ListPluginsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void load(Consumer<List<PluginInfo>> onLoaded, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, service::listPlugins, onLoaded,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
