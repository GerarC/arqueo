package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Looks at the plugins folder again off the UI thread, and hands back the plugins as they are now. */
public final class RescanPluginsPresenter {

    private final RescanPluginsServicePort service;
    private final Executor background;
    private final Executor ui;

    public RescanPluginsPresenter(RescanPluginsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void rescan(Consumer<List<PluginInfo>> onLoaded, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, service::rescanPlugins, onLoaded,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
