package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Lists the categories off the UI thread and reports the outcome to the caller. */
public final class ListCategoriesPresenter {

    private final ListCategoriesServicePort service;
    private final Executor background;
    private final Executor ui;

    public ListCategoriesPresenter(ListCategoriesServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void list(Consumer<List<Category>> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> service.listCategories(),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
