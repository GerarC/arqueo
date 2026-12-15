package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter;

import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Lists the actions with their shortcuts off the UI thread. */
public final class ListKeybindingsPresenter {

    private final ListKeybindingsServicePort service;
    private final Executor background;
    private final Executor ui;

    public ListKeybindingsPresenter(ListKeybindingsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void load(Consumer<List<KeybindingEntry>> onLoaded, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, service::listKeybindings, onLoaded,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
