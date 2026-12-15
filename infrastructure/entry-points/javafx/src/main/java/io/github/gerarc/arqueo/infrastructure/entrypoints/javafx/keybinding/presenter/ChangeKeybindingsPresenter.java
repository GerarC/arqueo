package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter;

import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Changes or resets shortcuts off the UI thread. */
public final class ChangeKeybindingsPresenter {

    private final SetKeybindingServicePort set;
    private final ResetKeybindingsServicePort reset;
    private final Executor background;
    private final Executor ui;

    public ChangeKeybindingsPresenter(SetKeybindingServicePort set, ResetKeybindingsServicePort reset,
            Executor background, Executor ui) {
        this.set = Objects.requireNonNull(set, "set");
        this.reset = Objects.requireNonNull(reset, "reset");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void set(String actionId, Optional<Shortcut> shortcut, Runnable onDone, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            set.setKeybinding(actionId, shortcut);
            return actionId;
        }, done -> onDone.run(), error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }

    /** Resets one action, or every action when the id is empty. */
    public void reset(Optional<String> actionId, Runnable onDone, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            reset.resetKeybindings(actionId);
            return actionId;
        }, done -> onDone.run(), error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
