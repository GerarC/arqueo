package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter;

import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Deletes one budget off the UI thread and reports the outcome to the caller. */
public final class DeleteBudgetPresenter {

    private final DeleteBudgetServicePort service;
    private final Executor background;
    private final Executor ui;

    public DeleteBudgetPresenter(DeleteBudgetServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void delete(UUID budgetId, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            service.deleteBudget(budgetId);
            return budgetId;
        }, id -> onSuccess.run(), error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
