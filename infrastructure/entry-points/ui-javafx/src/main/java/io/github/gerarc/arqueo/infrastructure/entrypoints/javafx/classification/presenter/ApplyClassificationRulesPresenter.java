package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Applies the classification rules off the UI thread and reports the outcome to the caller. */
public final class ApplyClassificationRulesPresenter {

    private final ApplyClassificationRulesServicePort service;
    private final Executor background;
    private final Executor ui;

    public ApplyClassificationRulesPresenter(ApplyClassificationRulesServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void apply(Consumer<ApplyResult> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> service.applyClassificationRules(),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
