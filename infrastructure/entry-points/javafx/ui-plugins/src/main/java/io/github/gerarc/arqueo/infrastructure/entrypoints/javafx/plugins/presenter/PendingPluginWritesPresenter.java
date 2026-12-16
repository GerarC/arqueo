package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.model.PendingWrite;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Lists the batches of plugin writes that wait for the user, and applies or discards one, off the UI thread. */
public final class PendingPluginWritesPresenter {

    private final ListPendingWritesServicePort list;
    private final ConfirmPendingWriteServicePort answer;
    private final Executor background;
    private final Executor ui;

    public PendingPluginWritesPresenter(ListPendingWritesServicePort list, ConfirmPendingWriteServicePort answer,
            Executor background, Executor ui) {
        this.list = Objects.requireNonNull(list, "list");
        this.answer = Objects.requireNonNull(answer, "answer");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void load(Consumer<List<PendingWrite>> onLoaded, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, list::listPendingWrites, onLoaded,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }

    /** Applies (or discards) the batch, then runs {@code onDone}. */
    public void answer(UUID id, boolean accept, Runnable onDone, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            answer.answerPendingWrite(id, accept);
            return Boolean.TRUE;
        }, ignored -> onDone.run(), error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
