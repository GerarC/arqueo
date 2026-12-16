package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Creates one custom category off the UI thread and reports the outcome to the caller. */
public final class CreateCategoryPresenter {

    private final CreateCategoryServicePort service;
    private final Executor background;
    private final Executor ui;

    public CreateCategoryPresenter(CreateCategoryServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void create(CreateCategoryCommand command, Consumer<Category> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> service.createCategory(command),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
