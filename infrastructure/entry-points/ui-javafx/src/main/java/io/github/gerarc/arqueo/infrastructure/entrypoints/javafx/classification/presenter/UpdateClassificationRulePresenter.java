package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Updates one classification rule off the UI thread and reports the outcome to the caller. */
public final class UpdateClassificationRulePresenter {

    private final UpdateClassificationRuleServicePort service;
    private final Executor background;
    private final Executor ui;

    public UpdateClassificationRulePresenter(UpdateClassificationRuleServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void update(UpdateClassificationRuleCommand command, Consumer<ClassificationRule> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> service.updateClassificationRule(command),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
