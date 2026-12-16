package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter;

import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Saves one budget off the UI thread and reports the outcome to the caller. */
public final class SaveBudgetPresenter {

    private final SaveBudgetServicePort service;
    private final Executor background;
    private final Executor ui;

    public SaveBudgetPresenter(SaveBudgetServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void save(SaveBudgetCommand command, Consumer<Budget> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> service.saveBudget(command), onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
