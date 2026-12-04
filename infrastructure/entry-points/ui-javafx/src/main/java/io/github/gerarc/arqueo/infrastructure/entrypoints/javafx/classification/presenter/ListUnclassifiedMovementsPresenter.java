package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.ListUnclassifiedMovementsPresenterConstants.EVERYTHING;

/** Lists the movements without an effective type or category off the UI thread and reports the outcome to the caller. */
public final class ListUnclassifiedMovementsPresenter {

    private final ListUnclassifiedMovementsServicePort service;
    private final Executor background;
    private final Executor ui;

    public ListUnclassifiedMovementsPresenter(ListUnclassifiedMovementsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void list(Consumer<List<UnclassifiedMovement>> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> service.listUnclassifiedMovements(EVERYTHING),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
